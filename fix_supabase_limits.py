import os
import re

def fix_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # Find blocks of .select { ... }
    # A block starts with .select { and ends with } (matching braces).
    # Since Kotlin braces can be nested, we can use a simpler approach:
    # find `.select { ... }` or `.select { ... }.decodeList(...)`
    # and check if `limit(` is inside the select lambda.
    
    # We will iterate character by character or use a regex to find select blocks.
    
    new_content = ""
    idx = 0
    while True:
        pos = content.find(".select {", idx)
        if pos == -1:
            new_content += content[idx:]
            break
            
        new_content += content[idx:pos + 9]
        
        # Find closing brace for this select block
        brace_count = 1
        i = pos + 9
        while i < len(content) and brace_count > 0:
            if content[i] == '{':
                brace_count += 1
            elif content[i] == '}':
                brace_count -= 1
            i += 1
            
        if brace_count == 0:
            block = content[pos + 9 : i - 1]
            if "limit(" not in block and "decodeSingleOrNull" not in content[i:]:
                # If decodeSingleOrNull is directly after, it's effectively limited by single decode?
                # Actually let's just check if it's decodeList
                after_block = content[i:i+30]
                if ".decodeList" in after_block or ".decodeSingleOrNull" not in after_block:
                    if "limit(" not in block:
                        # Append order and limit before closing brace
                        if block.strip() == "":
                            modified_block = '\norder("created_at", Order.DESCENDING)\nlimit(50)\n'
                        else:
                            # Add order and limit at the end of the block
                            # Assuming block ends with some indentation
                            lines = block.split('\n')
                            indent = " " * 12
                            if len(lines) > 1:
                                last_line = lines[-1]
                                indent = last_line[:len(last_line) - len(last_line.lstrip())]
                                if not indent:
                                    indent = "                "
                            modified_block = block + f'\n{indent}order("created_at", Order.DESCENDING)\n{indent}limit(50)\n{indent[:-4] if len(indent)>=4 else ""}'
                        new_content += modified_block + "}"
                        idx = i
                        continue
                        
        new_content += content[pos + 9: i]
        idx = i

    with open(filepath, 'w') as f:
        f.write(new_content)

fix_file("/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt")
fix_file("/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/repository/schedule/ScheduleRepository.kt")
print("Done!")
