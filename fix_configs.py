#!/usr/bin/env python3
import os
import re

rust_root = r"C:/Users/李俊飞/Documents/ChatGPT/suiying/.worktrees/rust-anything-whole-app-26d5/rust"
ndk_base = r"C:/Users/李俊飞/AppData/Local/Android/Sdk/ndk/27.2.12479018/toolchains/llvm/prebuilt/windows-x86_64/bin"

old_linker_prefix = r"R:/toolchains/llvm/prebuilt/windows-x86_64/bin"
new_linker_prefix = ndk_base

fixed = 0
for crate in os.listdir(rust_root):
    config_path = os.path.join(rust_root, crate, ".cargo", "config.toml")
    if not os.path.isfile(config_path):
        continue
    with open(config_path, "r", encoding="utf-8") as f:
        content = f.read()
    if old_linker_prefix in content:
        # 替换 linker 路径
        content = content.replace(old_linker_prefix, new_linker_prefix)
        # 替换 target-dir
        content = re.sub(r'target-dir = "C:/ra-target/[^"]*"', f'target-dir = "D:/ra-target/{crate}"', content)
        content = re.sub(r'target-dir = "C:\\\\ra-target\\\\[^"]*"', f'target-dir = "D:/ra-target/{crate}"', content)
        with open(config_path, "w", encoding="utf-8") as f:
            f.write(content)
        print(f"Fixed: {crate}")
        fixed += 1

print(f"Total fixed: {fixed}")
