import re,json,shutil,os,glob
S='/root/neko-ui/src/Natives/'
L=dict(re.findall(r'^"(.+?)"\s*=\s*"(.*)";',open(S+'resources/en.lproj/Localizable.strings',errors='ignore').read(),re.M))
t=lambda k,d=None:L.get(k,d or k).replace('\\n','\n').replace('\\"','"')
src=open(S+'LauncherPreferencesViewController.m').read()
m=re.search(r'prefSections\s*=\s*@\[(.*?)\]',src,re.S); names=re.findall(r'@"(\w+)"',m.group(1))
body=src[src.find('prefContents'):]
secs=[]
for c in re.split(r'@\{(?=\s*@"(?:key|icon)")',body)[1:]:
    k=re.match(r'\s*@"key":\s*@"(\w+)"',c); ic=re.search(r'@"icon":\s*@"([\w.]+)"',c)
    if not k:
        n=names[len(secs)] if len(secs)<len(names) else 'other'
        secs.append({'title':t('preference.section.'+n,n),'rows':[]}); continue
    if not secs: continue
    ty=re.search(r'type\w+|childPane|class',c); k=k.group(1)
    mn=re.search(r'@"min":\s*@\(?(-?\d+)',c); mx=re.search(r'@"max":\s*@\(?\(?(-?\d+)',c)
    title=L.get('preference.title.'+k) or L.get('preference.title.mg_'+k) or k.replace('_',' ').capitalize()
    secs[-1]['rows'].append({'title':title,'detail':L.get('preference.detail.'+k,''),'type':ty.group(0) if ty else '','min':int(mn.group(1)) if mn else 0,'max':int(mx.group(1)) if mx else 100})
keys={'News':'News','Profiles':'Profiles','Settings':'Settings','controls':'launcher.menu.custom_controls','jar':'launcher.menu.execute_jar','logs':'login.menu.sendlogs','play':'Play','select':'login.option.select','summary':'neko.news.summary','instance':'profile.section.instance','plist':'profile.section.profiles','gamedir':'preference.title.game_directory','sep':'profile.title.separate_preference','sepd':'profile.detail.separate_preference','version':'Specify version...'}
json.dump({'s':{a:t(b) for a,b in keys.items()},'prefs':secs},open('assets/ui.json','w'))
for d in glob.glob(S+'Assets.xcassets/*.imageset'):
    p=sorted(glob.glob(d+'/*.png'),key=os.path.getsize)
    if p: shutil.copy(p[-1],'res/drawable-nodpi/'+re.sub(r'\W','_',os.path.basename(d)[:-9]).lower()+'.png')
i=glob.glob(S+'Assets.xcassets/AppIcon-Light.appiconset/1024x1024.png')[0]; shutil.copy(i,'res/drawable-nodpi/appicon.png')
print([(s['title'],len(s['rows'])) for s in secs]); print(os.listdir('res/drawable-nodpi'))
