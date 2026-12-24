import re
def parse(s):
    i=0
    def ws():
        nonlocal i
        while s[i] in ' ,': i+=1
    def val():
        nonlocal i
        ws()
        if s[i]=='{':
            i+=1; d={}
            while True:
                ws()
                if s[i]=='}': i+=1; return d
                k=key(); ws(); assert s[i]==':',s[i-20:i+20]; i+=1; d[k]=val()
        if s[i]=='[':
            i+=1; l=[]
            if s[i+1]==';': l.append(s[i]); i+=2
            while True:
                ws()
                if s[i]==']': i+=1; return l
                l.append(val())
        if s[i] in '"\'':
            q=s[i]; j=i+1
            while s[j]!=q:
                if s[j]=='\\': j+=1
                j+=1
            r=s[i:j+1]; i=j+1; return r
        m=re.compile(r'[^,\]}]+').match(s,i); i=m.end(); return m.group()
    def key():
        nonlocal i
        if s[i]=='"':
            j=s.index('"',i+1); r=s[i+1:j]; i=j+1; return r
        m=re.compile(r'[^:]+').match(s,i); i=m.end(); return m.group()
    return val()
def load(f):
    d={}; b=set()
    for l in open(f):
        m=re.search(r'\]: (.*?) has the following (entity|block) data: (.*)$',l)
        if m:
            v=parse(m[3]); k=[t for t in v.get('Tags',[]) if 't_' in t][0] if m[2]=='entity' else m[1]
            d[k]=v
        m=re.search(r' B (\w+)$',l)
        if m: b.add(m[1])
    return d,b
A,ab=load('build/wc-forge.log'); B,bb=load('build/wc-fabric.log')
print(len(A),len(B),'only A',set(A)-set(B),'only B',set(B)-set(A)); print('blocks',len(ab),len(bb),ab^bb)
from collections import Counter,defaultdict
diff=defaultdict(list)
def cmp(p,x,y,k):
    if isinstance(x,dict) and isinstance(y,dict):
        for q in sorted(set(x)|set(y)): cmp(p+'.'+q,x.get(q,'<none>'),y.get(q,'<none>'),k)
    elif isinstance(x,list) and isinstance(y,list) and len(x)==len(y):
        for a,b in zip(x,y): cmp(p+'[]',a,b,k)
    elif x!=y: diff[p].append((k,str(x)[:70],str(y)[:70]))
for k in A:
    if k in B: cmp('',A[k],B[k],k)
for p,v in sorted(diff.items(),key=lambda t:-len(t[1])): print(p,len(v),v[:3])
