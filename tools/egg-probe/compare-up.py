# 使い方: compare-up.py <結果-upcmp.txt> <卵ファイルのフォルダ>
import sys,re,collections
sys.setrecursionlimit(10000)
f,eggs=sys.argv[1:3]
def parse(s):
    i=0
    def st(q):
        nonlocal i; r=[]; i+=1
        while s[i]!=q:
            if s[i]=='\\': i+=1
            r.append(s[i]); i+=1
        i+=1; return ''.join(r)
    def val():
        nonlocal i
        c=s[i]
        if c=='{':
            i+=1; d={}
            while s[i]!='}':
                if s[i] in ', ': i+=1; continue
                if s[i] in '"\'': k=st(s[i])
                else:
                    j=i
                    while s[i]!=':': i+=1
                    k=s[j:i]
                i+=1; d[k]=val()
            i+=1; return d
        if c=='[':
            i+=1; l=[]
            if s[i:i+2] in('I;','B;','L;'): i+=2
            while s[i]!=']':
                if s[i] in ', ': i+=1; continue
                l.append(val())
            i+=1; return l
        if c in '"\'': return st(c)
        j=i
        while s[i] not in ',]}': i+=1
        t=s[j:i]
        try: return round(float(re.sub(r'[bslfdBSLFD]$','',t)),4)
        except ValueError: return t
    return val()
SKIP={'Paper.Origin','Paper.OriginWorld','Spigot.ticksLived','Tags','UUID','Pos','Motion','Rotation','Age','TicksFrozen','current_impulse_context_reset_grace_time','OnGround','Paper.SpawnReason','WorldUUIDLeast','WorldUUIDMost'}
def flat(d):
    r={}
    for k,v in d.items():
        if k in SKIP: continue
        if k=='attributes':
            for a in v:
                r['attr:'+a['id'][10:]]=a['base']; m=sorted((x['id'],x['amount']) for x in a.get('modifiers',[]) if 'random_spawn' not in x['id'])
                if m: r['attrmod:'+a['id'][10:]]=str(m)
        elif k in('Offers','VillagerData','Brain') and isinstance(v,dict):
            for a,b in v.items():
                if a=='memories':
                    for m,n in b.items(): r['memory:'+m]='あり'
                else: r[k+'.'+a]=str(b)
        else: r[k]=str(v)
    return r
U={}
for l in open(f,encoding='utf-8'):
    a=l.rstrip('\n').split('\t')
    if a[0]=='U': U[a[1]]=(a[2],a[3],flat(parse(a[5])))
ids=sorted({int(k[3:]) for k in U}); same=0; rnd=collections.Counter(); D=collections.defaultdict(list)
for i in ids:
    if any(f'{t}_{i}' not in U for t in('up','eg','eh')): print('欠け',i); continue
    k,t,u=U[f'up_{i}']; e,h=U[f'eg_{i}'][2],U[f'eh_{i}'][2]; y=open(f'{eggs}/{k}.yml',encoding='utf-8',errors='replace').read(); old='旧' if 'gen_plugin_version' not in y else '新'; d=0
    for q in set(u)|set(e):
        if u.get(q)==e.get(q): continue
        if e.get(q)!=h.get(q): rnd[(t if False else q)]+=1; continue
        D[q].append((k,t,old,u.get(q),e.get(q))); d=1
    same+=not d
print('比べた数',len(ids),'違いなし(乱数を除く)',same); print('乱数の項目',rnd.most_common(30))
for q,l in sorted(D.items(),key=lambda x:-len(x[1])):
    print(f'## {q} {len(l)}件',dict(collections.Counter(x[1]+x[2] for x in l).most_common(8)))
    for (a,b),c in collections.Counter((str(x[3])[:170],str(x[4])[:170]) for x in l).most_common(4): print('     ',c,'| 更新:',a,'| 卵:',b)
