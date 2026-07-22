import os
import re

def fix_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # We want to find: .select { ... }.decodeList<Type>()
    # where the block does not contain limit(
    
    # Let's match line by line or handle one-liners
    lines = content.split('\n')
    new_lines = []
    
    i = 0
    while i < len(lines):
        line = lines[i]
        
        # Check one-liners: .select { ... }.decodeList
        if '.select {' in line and '.decodeList<' in line and 'limit(' not in line:
            # Insert order and limit inside the select block
            # Example: client.postgrest["geofences"].select { filter { eq("childId", childId) } }.decodeList<GeofenceData>()
            # We want: client.postgrest["geofences"].select { filter { eq("childId", childId) }; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50) }.decodeList<GeofenceData>()
            
            # Or use Order.DESCENDING if Order is imported
            line = re.sub(r'(\.select\s*\{\s*.*?)(\s*\}\s*\.decodeList)', r'\1; order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING); limit(50)\2', line)
            new_lines.append(line)
        elif '.select {' in line and 'limit(' not in line and '.decodeList' not in line:
            # Might be multi-line
            # Check if this block has a decodeList at the end
            block_lines = [line]
            has_limit = False
            j = i + 1
            brace_count = line.count('{') - line.count('}')
            while j < len(lines) and brace_count > 0:
                brace_count += lines[j].count('{') - lines[j].count('}')
                if 'limit(' in lines[j]:
                    has_limit = True
                block_lines.append(lines[j])
                j += 1
                
            if j < len(lines) and '.decodeList' in lines[j]:
                if 'limit(' in lines[j]:
                    has_limit = True
                block_lines.append(lines[j])
                j += 1
                
            is_decode_list = any('.decodeList' in bl for bl in block_lines)
            
            if not has_limit and is_decode_list:
                # Need to inject order and limit before the closing brace of the select block
                # The closing brace is in block_lines[-2] or block_lines[-1]
                # Let's just insert before the last '}' before .decodeList
                block_text = '\n'.join(block_lines)
                last_brace_idx = block_text.rfind('}')
                if last_brace_idx != -1:
                    indent = " " * 12
                    injection = f'\n{indent}order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)\n{indent}limit(50)\n    '
                    new_block_text = block_text[:last_brace_idx] + injection + block_text[last_brace_idx:]
                    new_lines.extend(new_block_text.split('\n'))
                else:
                    new_lines.extend(block_lines)
            else:
                new_lines.extend(block_lines)
            i = j - 1
        else:
            new_lines.append(line)
        i += 1

    with open(filepath, 'w') as f:
        f.write('\n'.join(new_lines))

# Undo previous changes
os.system("git checkout safenestparent/app/src/main/java/com/safenest/parent/data/repository/schedule/ScheduleRepository.kt")

fix_file("/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/remote/SupabaseDataSource.kt")
fix_file("/data/data/com.termux/files/home/safenest-ecosystem-local/safenestparent/app/src/main/java/com/safenest/parent/data/repository/schedule/ScheduleRepository.kt")
print("Done!")
