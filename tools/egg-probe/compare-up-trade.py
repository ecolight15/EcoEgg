# 使い方: compare-up-trade.py <結果-upcmp.txt> <卵ファイルのフォルダ>
# T の行は、レベル・経験値・件数が「その回の取引のあと」、取引の一覧が「取引の前」の値
import sys,re,collections
f,eggs=sys.argv[1:3]; T=collections.defaultdict(dict); U={}; C=collections.Counter
for l in open(f,encoding='utf-8'):
    a=l.rstrip('\n').split('\t')
    if a[0]=='T': T[a[2]][int(a[1])]=(a[3],int(a[4]),int(a[5]),int(a[6]),int(a[7]))+(a[8],)
    if a[0]=='U' and a[3]=='villager':
        g=lambda k:re.search(r'get'+k+r'=([^,}]+)',a[4])[1]; U[a[1]]=(a[2],g('Profession'),int(g('VillagerLevel')),int(g('VillagerExperience')))
ids=[k[3:] for k in U if k.startswith('up_')]; cnt=lambda k:T[k][0][5].count(' | ')
has=[i for i in ids if cnt('up_'+i) or cnt('eg_'+i)]; print('村人',len(ids),'取引あり',len(has))
print('取引前: 職業・レベル・経験値・件数が同じ',sum(U['up_'+i][1:]==U['eg_'+i][1:] and cnt('up_'+i)==cnt('eg_'+i) for i in ids))
for r in range(5): print('1回取引したあと' if r==0 else f'{r}回目のレベル上げのあと','職業・レベル・件数が同じ',sum(T['up_'+i][r][:2]+T['up_'+i][r][3:4]==T['eg_'+i][r][:2]+T['eg_'+i][r][3:4] for i in ids),'/',len(ids))
for t in('up_','eg_'):
    one=C(); lv=C(); need=C(); keep=True
    for i in has:
        p=(U[t+i][2],cnt(t+i),U[t+i][3])
        for r in range(5):
            q=T[t+i][r]
            if r==0: one[('レベルが上がった' if q[1]>p[0] else 'そのまま',f'追加{q[3]-p[1]}件')]+=1
            if q[1]>p[0]: lv[(f'Lv{p[0]}→{q[1]}',f'+{q[3]-p[1]}件')]+=1
            p=(q[1],q[3])
        n=[[re.sub(r' \d+/(\d+)',r' /\1',x) for x in T[t+i][r][5].split(' | ')[:-1]] for r in range(6)]; keep&=all(n[r+1][:len(n[r])]==n[r] for r in range(5))
    print('更新' if t=='up_' else '卵　','1回の取引で:',dict(one),'\n      レベル上げ:',sorted(lv.items()),'\n      最後にLv5',sum(T[t+i][5][1]==5 for i in has),'前からの取引がすべて残る',keep)
print('最初のレベルと経験値',C((U['eg_'+i][2],'次のレベルに足りている' if U['eg_'+i][3]>={1:10,2:70,3:150,4:250,5:10**9}[U['eg_'+i][2]] else '') for i in has))
