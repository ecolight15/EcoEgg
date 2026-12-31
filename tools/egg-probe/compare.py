import re,sys,collections
def parse(s):
    s=s.strip()[1:-1]; d={}
    for m in re.finditer(r'(?:^|, )(\w+)=(.*?)(?=, (?:get\w+|is\w+|canBreed|effects|equip|health|job|owner|speed|trade\d+|trust)=|$)',s): d[m.group(1)]=m.group(2)
    return d
def load(f):
    r=collections.OrderedDict();k=None
    for l in open(f,encoding='utf-8'):
        l=l.rstrip('\n')
        if l.startswith('HATCH'): k=l.split()[1];r[k]={'st':l}
        elif k and l.startswith('  was '): r[k]['was']=parse(l[6:])
        elif k and l.startswith('  now '): r[k]['now']=parse(l[6:])
        elif not l.startswith('  '): k=None
    return r
new=load(sys.argv[1]); old=load(sys.argv[2]) if len(sys.argv)>2 else {}
agg=collections.defaultdict(list)
for k,v in new.items():
    if 'now' not in v: print(v['st']);continue
    for f in sorted(set(v['was'])|set(v['now'])):
        a=v['was'].get(f);b=v['now'].get(f); o=old.get(k,{}).get('now',{}).get(f) if old else None
        if a!=b: agg[(f,'旧版でも同じずれ' if old and o==b else ('旧版では一致' if old and o==a else ('旧=%s'%o if old else '')))].append((k,a,b))
for (f,t),l in agg.items():
    print(f"## {f} {t} n={len(l)}")
    for x in l[:int(sys.argv[3]) if len(sys.argv)>3 else 6]: print('   ',x[0],'|',str(x[1])[:230],'->',str(x[2])[:230])
