import re

# 读取文件
with open('statistics.js', 'r', encoding='utf-8') as f:
    content = f.read()

# 查找并替换有问题的formatter函数
old_pattern = r"formatter: function\(value\) \{\s*return value\.length > 15 \? value\.substring\(0, 15\) \+ '\.\.\.' : value;\s*\}"

new_code = """formatter: function(value) {
                        // 使用Array.from正确处理多字节字符（如Emoji、中文等）
                        const chars = Array.from(value);
                        return chars.length > 15 ? chars.slice(0, 15).join('') + '...' : value;
                    }"""

# 替换
content = re.sub(old_pattern, new_code, content, flags=re.MULTILINE | re.DOTALL)

# 写回文件
with open('statistics.js', 'w', encoding='utf-8') as f:
    f.write(content)

print("修复完成！")
