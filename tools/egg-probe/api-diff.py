import re,sys
def load(v):
    d={};cur=None
    for l in open(v+'.txt',encoding='utf-8',errors='replace'):
        l=l.rstrip()
        if l.startswith('Compiled'):continue
        if l and not l.startswith(' ') and l!='}':
            m=re.search(r'(class|interface|enum) ([\w.$]+)',l);cur=m.group(2);d[cur]={'_h':l,'m':set()}
        elif cur and l.startswith('  '): d[cur]['m'].add(l.strip())
    return d
vs=sys.argv[1:]
D=[load(v) for v in vs]
for a,b,va,vb in zip(D,D[1:],vs,vs[1:]):
    print('#####',va,'->',vb)
    for c in sorted(set(a)|set(b)):
        if c.endswith('.Material'): continue
        s=c.replace('org.bukkit.','')
        if c not in b: print('CLASS-',s)
        elif c not in a: print('CLASS+',s,b[c]['_h'].split('extends')[-1][:120])
        else:
            if a[c]['_h']!=b[c]['_h']: print('HEAD ',s,'\n   ',a[c]['_h'],'\n   ',b[c]['_h'])
            for m in sorted(a[c]['m']-b[c]['m']): print('  - ',s,m)
            for m in sorted(b[c]['m']-a[c]['m']): print('  + ',s,m)
