import io

# --- ChunkLoaderBlock: ticker 修复 ---
p = 'src/main/java/net/liansuiyue/operitmc/ChunkLoaderBlock.java'
s = open(p).read()
old = "\t\tif (world instanceof ServerLevel) {\n\t\t\treturn validateTicker(type, OperitMod.CHUNK_LOADER_BE, ChunkLoaderBlockEntity::serverTick);\n\t\t}\n\t\treturn null;"
new = "\t\tif (world instanceof ServerLevel && type == OperitMod.CHUNK_LOADER_BE) {\n\t\t\treturn (BlockEntityTicker<T>) (BlockEntityTicker<ChunkLoaderBlockEntity>) ChunkLoaderBlockEntity::serverTick;\n\t\t}\n\t\treturn null;"
assert s.count(old) == 1, 'block anchor not found: %d' % s.count(old)
s = s.replace(old, new)
# 需要 SuppressWarnings 抑制 unchecked cast 警告（非错误，可忽略）
open(p, 'w').write(s)
print('1. block ticker patched')

# --- ChunkTicketHelper: 反射访问私有字段 ---
p = 'src/main/java/net/liansuiyue/operitmc/ChunkTicketHelper.java'
s = open(p).read()
old = "\t\tvar chunkMap = world.getChunkSource().chunkMap;\n\t\tvar ticketStorage = chunkMap.ticketStorage;"
new = (
"\t\tjava.lang.reflect.Field cmF = world.getChunkSource().getClass().getField(\"chunkMap\");\n"
"\t\tcmF.setAccessible(true);\n"
"\t\tObject chunkMap = cmF.get(world.getChunkSource());\n"
"\t\tjava.lang.reflect.Field tsF = chunkMap.getClass().getField(\"ticketStorage\");\n"
"\t\ttsF.setAccessible(true);\n"
"\t\tObject ticketStorage = tsF.get(chunkMap);"
)
cnt = s.count(old)
assert cnt == 2, 'ticket anchor count=%d' % cnt
s = s.replace(old, new)
open(p, 'w').write(s)
print('2. ticket helper reflect patched x2')

# --- OperitMod: BlockEntityType 构造 ---
p = 'src/main/java/net/liansuiyue/operitmc/OperitMod.java'
s = open(p).read()
old = "BlockEntityType.Builder.create(ChunkLoaderBlockEntity::new, CHUNK_LOADER).build(null));"
new = "new BlockEntityType<>(ChunkLoaderBlockEntity::new, CHUNK_LOADER));"
assert s.count(old) == 1, 'BE anchor=%d' % s.count(old)
s = s.replace(old, new)
open(p, 'w').write(s)
print('3. BE type patched')