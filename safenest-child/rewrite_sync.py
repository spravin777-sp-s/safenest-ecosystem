import re

with open('/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/workers/SyncWorker.kt', 'r') as f:
    content = f.read()

# Pattern:
# rows.forEach { varName ->
#     try {
#         client.from("tableName").upsert(mapOf(
#             ...
#         ))
#     } catch (e: Exception) { ... }
# }

pattern = re.compile(
    r'rows\.forEach\s*\{\s*([a-zA-Z0-9_]+)\s*->\s*'
    r'try\s*\{\s*'
    r'client\.from\("([^"]+)"\)\.upsert\(mapOf\(\s*'
    r'(.*?)\s*\)\)\s*'
    r'\}\s*catch\s*\(([^)]+)\)\s*\{\s*(.*?)\s*\}\s*'
    r'\}',
    re.DOTALL
)

def repl(m):
    varName = m.group(1)
    tableName = m.group(2)
    mapContent = m.group(3)
    catchParam = m.group(4)
    catchBody = m.group(5)
    
    return f"""rows.chunked(50).forEach {{ chunk ->
                    try {{
                        val payload = chunk.map {{ {varName} ->
                            mapOf(
                                {mapContent}
                            )
                        }}
                        client.from("{tableName}").upsert(payload)
                    }} catch ({catchParam}) {{ {catchBody} }}
                }}"""

new_content = pattern.sub(repl, content)

with open('/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/workers/SyncWorker.kt', 'w') as f:
    f.write(new_content)
