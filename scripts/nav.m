#import <UIKit/UIKit.h>
// NEKO_NAV="menu 2;sel 0 0" ; NEKO_DUMP=/đường/dẫn.txt  (chỉ dùng trên Simulator)
@interface NSObject (Neko)
- (void)toggleDetailVisibility;
- (void)_presentMenuAtLocation:(CGPoint)p;
@end
static NSString *rgba(UIColor *c, UIView *v) {
  if (!c) return @"-"; CGFloat r,g,b,a;
  if (![[c resolvedColorWithTraitCollection:v.traitCollection] getRed:&r green:&g blue:&b alpha:&a]) return @"?";
  return [NSString stringWithFormat:@"#%02X%02X%02X/%.2f",(int)(r*255),(int)(g*255),(int)(b*255),a];
}
static void walk(UIView *v, int d, NSMutableString *out) {
  if (v.hidden || v.alpha < 0.01) return;
  CGRect f = [v convertRect:v.bounds toView:nil];
  [out appendFormat:@"%*s%@ %.1f,%.1f %.1fx%.1f bg=%@", d, "", NSStringFromClass(v.class), f.origin.x, f.origin.y, f.size.width, f.size.height, rgba(v.backgroundColor, v)];
  if (v.layer.cornerRadius > 0) [out appendFormat:@" r=%.1f", v.layer.cornerRadius];
  if ([v isKindOfClass:UILabel.class]) { UILabel *l = (id)v; [out appendFormat:@" font=%@@%.1f color=%@ \"%@\"", l.font.fontName, l.font.pointSize, rgba(l.textColor, v), [l.text stringByReplacingOccurrencesOfString:@"\n" withString:@"\\n"]]; }
  if ([v isKindOfClass:UITextField.class]) [out appendFormat:@" field \"%@\" ph=\"%@\"", ((UITextField *)v).text, ((UITextField *)v).placeholder];
  [out appendString:@"\n"];
  for (UIView *s in v.subviews) walk(s, d + 1, out);
}
static UIView *find(UIView *v, BOOL (^ok)(UIView *)) {
  if (!v.hidden && ok(v)) return v;
  for (UIView *s in v.subviews) { UIView *r = find(s, ok); if (r) return r; }
  return nil;
}
static UIWindow *mainWindow(void) {
  for (UIScene *s in UIApplication.sharedApplication.connectedScenes) for (UIWindow *w in ((UIWindowScene *)s).windows)
    if ([w.rootViewController isKindOfClass:UISplitViewController.class]) return w;
  return nil;
}
static UIViewController *topVC(void) {
  UISplitViewController *sp = (id)mainWindow().rootViewController;
  UIViewController *v = sp;
  while (v.presentedViewController) v = v.presentedViewController;
  if (v == sp) v = sp.viewControllers.lastObject;
  if ([v isKindOfClass:UINavigationController.class]) v = ((UINavigationController *)v).topViewController;
  return v;
}
static void run(NSString *cmd) {
  NSArray<NSString *> *a = [cmd componentsSeparatedByString:@" "];
  UISplitViewController *sp = (id)mainWindow().rootViewController;
  NSLog(@"[neko] %@ on %@", cmd, topVC().class);
  if ([a[0] isEqualToString:@"menu"]) {
    UITableViewController *m = (id)((UINavigationController *)sp.viewControllers[0]).viewControllers[0];
    [m tableView:m.tableView didSelectRowAtIndexPath:[NSIndexPath indexPathForRow:a[1].intValue inSection:0]];
  } else if ([a[0] isEqualToString:@"side"]) {
    sp.preferredDisplayMode = UISplitViewControllerDisplayModeOneOverSecondary;
  } else if ([a[0] isEqualToString:@"sel"] || [a[0] isEqualToString:@"scroll"]) {
    UITableView *t = (id)find(topVC().view, ^BOOL(UIView *v) { return [v isKindOfClass:UITableView.class]; });
    if ([a[0] isEqualToString:@"scroll"]) { [t setContentOffset:CGPointMake(0, a[1].intValue - t.adjustedContentInset.top) animated:NO]; return; }
    NSIndexPath *ip = [NSIndexPath indexPathForRow:a[2].intValue inSection:a[1].intValue];
    if (t && ip.section < t.numberOfSections && ip.row < [t numberOfRowsInSection:ip.section]) {
      [t scrollToRowAtIndexPath:ip atScrollPosition:UITableViewScrollPositionNone animated:NO];
      [t.delegate tableView:t didSelectRowAtIndexPath:ip];
    }
  } else if ([a[0] isEqualToString:@"help"]) {
    if ([topVC() respondsToSelector:@selector(toggleDetailVisibility)]) [(id)topVC() toggleDetailVisibility];
  } else if ([a[0] isEqualToString:@"acct"]) {
    UINavigationBar *bar = topVC().navigationController.navigationBar;
    UIButton *b = (id)find(bar, ^BOOL(UIView *v) { return [v isKindOfClass:UIButton.class] && [(UIButton *)v imageForState:UIControlStateNormal].size.width > 0 && v.bounds.size.width >= 36 && !((UIButton *)v).menu && ![NSStringFromClass(v.class) hasPrefix:@"_"]; });
    [b sendActionsForControlEvents:UIControlEventPrimaryActionTriggered];
  } else if ([a[0] isEqualToString:@"plus"]) {
    UINavigationBar *bar = topVC().navigationController.navigationBar;
    UIView *b = find(bar, ^BOOL(UIView *v) { return [v isKindOfClass:UIControl.class] && ((UIControl *)v).contextMenuInteraction != nil; });
    [(id)((UIControl *)b).contextMenuInteraction _presentMenuAtLocation:CGPointZero];
  } else if ([a[0] isEqualToString:@"version"]) {
    UIView *f = find(mainWindow(), ^BOOL(UIView *v) { return [NSStringFromClass(v.class) isEqualToString:@"PickTextField"]; });
    [f becomeFirstResponder];
  }
}
static void dump(void) {
  const char *p = getenv("NEKO_DUMP"); if (!p) return;
  NSMutableString *out = [NSMutableString string];
  for (UIScene *s in UIApplication.sharedApplication.connectedScenes) for (UIWindow *w in ((UIWindowScene *)s).windows) {
    [out appendFormat:@"== window %@ safeTop=%.1f safeBottom=%.1f\n", w.class, w.safeAreaInsets.top, w.safeAreaInsets.bottom];
    walk(w, 0, out);
  }
  [out writeToFile:@(p) atomically:YES encoding:NSUTF8StringEncoding error:nil];
}
__attribute__((constructor)) static void nekoNav(void) {
  const char *p = getenv("NEKO_NAV"); if (!p) return;
  NSArray *cmds = [@(p) componentsSeparatedByString:@";"];
  double t = 7;
  for (NSString *c in cmds) {
    dispatch_after(dispatch_time(DISPATCH_TIME_NOW, (int64_t)(t * NSEC_PER_SEC)), dispatch_get_main_queue(), ^{ if (mainWindow()) run(c); });
    t += 2;
  }
  dispatch_after(dispatch_time(DISPATCH_TIME_NOW, (int64_t)((t + 1.5) * NSEC_PER_SEC)), dispatch_get_main_queue(), ^{ dump(); });
}
