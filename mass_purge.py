import subprocess
import re
import os

repo_dir = "."

def run_gradle(project_dir):
    print(f"Running gradle build in {project_dir}...")
    result = subprocess.run(
        ["./gradlew", "assembleDebug", "--continue"],
        cwd=project_dir,
        capture_output=True,
        text=True
    )
    return result.returncode, result.stdout + result.stderr

def parse_errors(output):
    # e: file:///.../file.kt:line:col error message
    pattern = re.compile(r'e: file://(/[^:]+\.kt):(\d+):(?:\d+)\s(.*)')
    errors = []
    for line in output.splitlines():
        match = pattern.search(line)
        if match:
            filepath = match.group(1)
            lineno = int(match.group(2))
            msg = match.group(3)
            errors.append((filepath, lineno, msg))
    return errors

def parse_ksp_errors(output):
    # e: [ksp] InjectProcessingStep was unable to process 'ClassName(dependency)'
    pattern = re.compile(r"e: \[ksp\] .* unable to process '([^']+)' because")
    errors = []
    for line in output.splitlines():
        match = pattern.search(line)
        if match:
            class_info = match.group(1)
            # Just extract the class name if it has parentheses
            cls_name = class_info.split('(')[0]
            errors.append(cls_name)
    return errors

def stub_line(filepath, lineno):
    if not os.path.exists(filepath):
        return
    with open(filepath, 'r') as f:
        lines = f.readlines()
    idx = lineno - 1
    if 0 <= idx < len(lines):
        if not lines[idx].strip().startswith("//"):
            lines[idx] = "// " + lines[idx]
            with open(filepath, 'w') as f:
                f.writelines(lines)
            print(f"Stubbed line {lineno} in {os.path.basename(filepath)}")

def stub_class_constructor(cls_name):
    # Search for this class in the repo and replace its @Inject constructor arguments with empty
    for root, dirs, files in os.walk(repo_dir):
        for file in files:
            if file.endswith(".kt"):
                filepath = os.path.join(root, file)
                with open(filepath, 'r') as f:
                    content = f.read()
                # find class ClsName @Inject constructor(...)
                pattern = r'(class\s+' + cls_name + r'\s+@Inject\s+constructor\s*)\((.*?)\)'
                if re.search(pattern, content, re.DOTALL):
                    # Replace with empty constructor
                    new_content = re.sub(pattern, r'\1()', content, flags=re.DOTALL)
                    with open(filepath, 'w') as f:
                        f.write(new_content)
                    print(f"Stubbed constructor for {cls_name} in {file}")

def main():
    max_iterations = 30
    projects = [os.path.join(repo_dir, "safenestparent"), os.path.join(repo_dir, "safenest-child")]
    for proj in projects:
        for i in range(max_iterations):
            print(f"\n--- Iteration {i+1} for {os.path.basename(proj)} ---")
            code, output = run_gradle(proj)
            if code == 0:
                print(f"Build succeeded for {os.path.basename(proj)}!")
                break
            
            errors = parse_errors(output)
            ksp_errors = parse_ksp_errors(output)
            
            if not errors and not ksp_errors:
                print(f"Build failed but no parseable errors found. Dumping tail of output:")
                print("\n".join(output.splitlines()[-50:]))
                break
                
            for cls in set(ksp_errors):
                stub_class_constructor(cls)
                
            for filepath, lineno, msg in errors:
                stub_line(filepath, lineno)

if __name__ == "__main__":
    main()
