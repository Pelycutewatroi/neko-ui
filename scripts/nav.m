#import <UIKit/UIKit.h>
__attribute__((constructor)) static void nekoNav(void) {
  const char *p = getenv("NEKO_NAV"); if (!p) return; int row = atoi(p);
  dispatch_after(dispatch_time(DISPATCH_TIME_NOW, 8*NSEC_PER_SEC), dispatch_get_main_queue(), ^{
    for (UIScene *s in UIApplication.sharedApplication.connectedScenes) for (UIWindow *w in ((UIWindowScene *)s).windows) {
      UISplitViewController *sp = (id)w.rootViewController; if (![sp isKindOfClass:UISplitViewController.class]) continue;
      UITableViewController *menu = (id)((UINavigationController *)sp.viewControllers[0]).viewControllers[0];
      if (row < 0) { sp.preferredDisplayMode = UISplitViewControllerDisplayModeOneOverSecondary; return; }
      [menu tableView:menu.tableView didSelectRowAtIndexPath:[NSIndexPath indexPathForRow:row inSection:0]];
    }
  });
}
