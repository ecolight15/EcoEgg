# 使い方: compare-bulk.py <旧版の結果> <新版の結果> <卵ファイルのフォルダ>
# 卵のフォルダにある全部の卵が、両方の結果にそろっていなければ終了コード 1 で止まる
import sys,os,re,collections
old,new,eggs=sys.argv[1:4]; src=open(os.path.join(os.path.dirname(os.path.abspath(__file__)),'compare.py'),encoding='utf-8').read(); g={}; exec(src[:src.index('def load')],g); parse=g['parse']
def load(x):
    r={}
    for l in open(x,encoding='utf-8'):
        if not l.startswith('B '): continue
        a=l.rstrip('\n').split('\t'); r[a[0][2:]]=(a[1],a[2] if len(a)>2 else '',a[3] if len(a)>3 else '')
    return r
o,n=load(old),load(new); every={f[:-4] for f in os.listdir(eggs) if re.fullmatch(r'-?\d+_-?\d+\.yml',f)}
for name,r in (('旧版',o),('新版',n)):
    if every-set(r): sys.exit(f'{name}の結果に無い卵が {len(every-set(r))} 件あります: {sorted(every-set(r))[:5]}')
print('失敗する卵が同じか',{k for k in o if o[k][0]!='ok'}=={k for k in n if n[k][0]!='ok'})
yml=lambda k:open(f'{eggs}/{k}.yml',encoding='utf-8',errors='replace').read()
Y={k:yml(k) for k in n}; key=lambda k,f:(re.search(rf'(?m)^{f}: *(.*?)\r?$',Y[k]) or [0,None])[1]
used={k:key(k,'used')=='true' for k in Y}; print('失敗のうち未使用',[ (k,n[k][0],key(k,'gen_type')) for k in n if n[k][0]!='ok' and not used[k]])
agg=collections.defaultdict(list); same=0; V=collections.Counter()
for k in n:
    if n[k][0]!='ok' or o[k][0]!='ok': continue
    a,b=parse(o[k][1]),parse(n[k][1]); d=False
    t=b.get('getType'); old=key(k,'gen_plugin_version') is None
    if t=='villager': V['旧形式' if old else '新形式']+=1
    for f in set(a)|set(b):
        if a.get(f)!=b.get(f): agg[('旧形式' if old else '新形式',f)].append((k,t,a.get(f),b.get(f))); d=True
    same+=not d
print('完全一致',same,'村人',dict(V))
for (v,f),l in sorted(agg.items(),key=lambda x:-len(x[1])):
    print(f'## {v} {f} {len(l)}件 未使用{sum(not used[x[0]] for x in l)} 種類',collections.Counter(x[1] for x in l).most_common(6))
    for (a,b),c in collections.Counter((str(x[2])[:150],str(x[3])[:150]) for x in l).most_common(3): print('     ',c,'|',a,'->',b)
