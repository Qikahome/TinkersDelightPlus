import struct, sys, gzip, os

def read(data, off):
    ty = data[off]; off += 1
    if ty == 0: return ('end'), off
    namelen = struct.unpack('>H', data[off:off+2])[0]; off += 2
    name = data[off:off+namelen].decode('utf-8'); off += namelen
    v, off = read_payload(data, off, ty)
    return (name, v), off

def read_payload(data, off, ty):
    if ty==1: return data[off], off+1
    if ty==2: return struct.unpack('>h',data[off:off+2])[0], off+2
    if ty==3: return struct.unpack('>i',data[off:off+4])[0], off+4
    if ty==4: return struct.unpack('>q',data[off:off+8])[0], off+8
    if ty==5: return struct.unpack('>f',data[off:off+4])[0], off+4
    if ty==6: return struct.unpack('>d',data[off:off+8])[0], off+8
    if ty==7:
        n=struct.unpack('>i',data[off:off+4])[0]; off+=4
        return data[off:off+n].hex(), off+n
    if ty==11:
        n=struct.unpack('>i',data[off:off+4])[0]; off+=4
        return list(struct.unpack('>'+'i'*n,data[off:off+4*n])), off+4*n
    if ty==12:
        n=struct.unpack('>i',data[off:off+4])[0]; off+=4
        return list(struct.unpack('>'+'q'*n,data[off:off+8*n])), off+8*n
    if ty==8:
        l=struct.unpack('>H',data[off:off+2])[0]; off+=2
        return data[off:off+l].decode('utf-8'), off+l
    if ty==9:
        et=data[off]; off+=1
        n=struct.unpack('>i',data[off:off+4])[0]; off+=4
        items=[]
        for _ in range(n):
            if et==10:
                d={}
                while True:
                    r, off = read(data, off)
                    if r=='end': break
                    d[r[0]]=r[1]
                items.append(d)
            else:
                v, off = read_payload(data, off, et)
                items.append(v)
        return items, off
    if ty==10:
        d={}
        while True:
            r, off = read(data, off)
            if r=='end': break
            d[r[0]]=r[1]
        return d, off
    raise Exception('unknown payload type '+str(ty))

def main(path):
    raw=open(path,'rb').read()
    if raw[:2]==b'\x1f\x8b': raw=gzip.decompress(raw)
    root, off = read(raw, 0)
    d = root[1]
    pal = d.get('palette', [])
    names=[]
    for e in pal:
        if isinstance(e, dict):
            names.append(e.get('Name'))
        else:
            names.append(e)
    sz = d.get('size')
    print('size=', sz)
    print('palette=', names)
    # markers: blocks referencing structure_block palette + their nbt, and entities
    sb_idx=[i for i,n in enumerate(names) if n=='minecraft:structure_block']
    for b in d.get('blocks', []):
        if b.get('state') in sb_idx:
            print('MARKER block pos=', b.get('pos'), 'nbt=', b.get('nbt'))
    print('entities count=', len(d.get('entities', [])))
    for e in d.get('entities', [])[:30]:
        nbt=e.get('nbt')
        print('ENTITY nbt=', nbt)

for p in sys.argv[1:]:
    print('\n==== '+os.path.basename(p)+' ====')
    main(p)