"""Minimal Minecraft NBT binary parser to dump structure palette + data markers."""
import gzip, struct, sys

TAG_END=0; TAG_BYTE=1; TAG_SHORT=2; TAG_INT=3; TAG_LONG=4; TAG_FLOAT=5; TAG_DOUBLE=6
TAG_BYTE_ARR=7; TAG_STRING=8; TAG_LIST=9; TAG_COMPOUND=10; TAG_INT_ARR=11; TAG_LONG_ARR=12

class R:
    def __init__(s, b): s.b=b; s.p=0
    def _r(s,n):
        d=s.b[s.p:s.p+n]; s.p+=n; return d
    def byte(s): return s.b[s.p-1] if (s._r(1)[0]==s.b[s.p-1]) else struct.unpack('>b',s._r(1))[0]
    def ubyte(s): return s.b[s.p-1]
    def short(s): return struct.unpack('>h',s._r(2))[0]
    def int(s): return struct.unpack('>i',s._r(4))[0]
    def long(s): return struct.unpack('>q',s._r(8))[0]
    def float(s): return struct.unpack('>f',s._r(4))[0]
    def double(s): return struct.unpack('>d',s._r(8))[0]
    def string(s):
        n=s.short()
        return s._r(n).decode('utf-8','replace')
    def named(s):
        tup=struct.unpack('>B',s._r(1))[0]
        return tup, s.string()

def parse(c):
    r=c
    def tag():
        t=struct.unpack('>B',r._r(1))[0]
        if t==TAG_END: return ('end',)
        name=r.string()
        return (t,name,val(t))
    def val(t):
        if t==TAG_BYTE: return r.byte()
        if t==TAG_SHORT: return r.short()
        if t==TAG_INT: return r.int()
        if t==TAG_LONG: return r.long()
        if t==TAG_FLOAT: return r.float()
        if t==TAG_DOUBLE: return r.double()
        if t==TAG_BYTE_ARR:
            n=r.int(); return list(r._r(n))
        if t==TAG_STRING: return r.string()
        if t==TAG_LIST:
            lt=struct.unpack('>B',r._r(1))[0]; n=r.int()
            return [val(lt) for _ in range(n)]
        if t==TAG_COMPOUND:
            d={}
            while True:
                tp=struct.unpack('>B',r._r(1))[0]
                if tp==TAG_END: break
                nm=r.string(); d[nm]=val(tp)
            return d
        if t==TAG_INT_ARR:
            n=r.int(); return [r.int() for _ in range(n)]
        if t==TAG_LONG_ARR:
            n=r.int(); return [r.long() for _ in range(n)]
        raise ValueError(t)
    return tag()

def dump(x, ind=0):
    if isinstance(x, tuple) and x[0]=='end': return
    tname,name,v = x if len(x)==3 else (None,None,x)
    pad=' '*ind
    if isinstance(v, dict):
        print(f"{pad}{name or ''}: {{")
        for k,val in v.items():
            dump(('X', k, val), ind+2)
        print(f"{pad}}}")
    elif isinstance(v, list):
        print(f"{pad}{name or ''}: [{len(v)} items]")
        if v:
            item=v[0]
            if isinstance(item,dict):
                # print first few as inline
                for i,it in enumerate(v[:12]):
                    keys={k:dump_inline(val) for k,val in it.items()}
                    print(f"{pad+'  '}{i}: {keys}")
                if len(v)>12: print(f"{pad+'  '}...")
    else:
        print(f"{pad}{name or ''}: {v!r}")

def dump_inline(v):
    if isinstance(v,dict):
        return {k:dump_inline(x) for k,x in v.items()}
    if isinstance(v,list):
        return [dump_inline(x) for x in v[:6]]
    return v

def main(path):
    raw=open(path,'rb').read()
    if raw[:2]==b'\x1f\x8b':
        c=gzip.decompress(raw)
    else:
        c=raw  # unzipped structure nbt (data version 3437+) may be raw; but usually still gzip
    r=R(c)
    root=c[0]
    # root tag byte = TAG_COMPOUND(10)
    js=parse(r)
    # js = (type, name, compound)
    _,_,comp=js
    size=comp.get('size')
    palette=comp.get('palette',[])
    palnames=[p.get('Name') for p in palette]
    print("SIZE:", size)
    print("PALETTE:")
    for i,p in enumerate(palette):
        props=p.get('Properties')
        print(f"  {i}: {p.get('Name')} {props if props else ''}")
    # blocks: encoded states
    blocks=comp.get('blocks',[])
    # entities
    ents=comp.get('entities',[])
    print("N ENTITIES:", len(ents))
    for e in ents[:20]:
        print("  entity:", e.get('nbt'))
    # structure blocks with marker (data)
    print("DATA MARKERS (structure blocks with data):")
    for b in blocks:
        nbt=b.get('nbt')
        if nbt:
            print("  ", b.get('pos'), nbt)

if __name__=='__main__':
    main(sys.argv[1])