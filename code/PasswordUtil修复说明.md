# PasswordUtil类找不到问题修复

## 问题
`java.lang.ClassNotFoundException: com.campus.forum.util.PasswordUtil`

## 原因分析
1. 类文件没有被正确编译
2. 项目需要重新编译
3. IDE缓存问题

## 解决方案

### 方案1：重新编译项目（推荐）

在项目根目录执行：

```bash
cd server
mvn clean compile
```

或者使用IDE：
- **IntelliJ IDEA**: Build -> Rebuild Project
- **Eclipse**: Project -> Clean -> Clean all projects

### 方案2：检查依赖

确保 `pom.xml` 中有以下依赖：

```xml
<!-- Spring Security (仅用于密码加密) -->
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-crypto</artifactId>
</dependency>
```

### 方案3：检查类文件

确保 `PasswordUtil.java` 文件存在于：
```
server/src/main/java/com/campus/forum/util/PasswordUtil.java
```

### 方案4：重启IDE和服务器

1. 关闭IDE
2. 删除 `server/target` 目录（如果存在）
3. 重新打开IDE
4. 重新编译项目
5. 重启Spring Boot服务

## 已修复的代码

✅ 已修复 `UserController.java` 中的导入：
- 添加了 `import com.campus.forum.util.PasswordUtil;`
- 修复了使用完全限定名的地方

## 验证修复

修复后，确保：
1. ✅ `PasswordUtil.java` 文件存在
2. ✅ 所有使用 `PasswordUtil` 的地方都正确导入
3. ✅ 项目已重新编译
4. ✅ Spring Boot服务已重启

## 如果问题仍然存在

如果重新编译后问题仍然存在，检查：

1. **检查类路径**：确保 `target/classes` 目录中有编译后的 `PasswordUtil.class` 文件
2. **检查包名**：确保包名是 `com.campus.forum.util`
3. **检查依赖**：确保 `spring-security-crypto` 依赖已正确下载

## 快速检查命令

```bash
# 检查类文件是否存在
ls server/target/classes/com/campus/forum/util/PasswordUtil.class

# 检查依赖
mvn dependency:tree | grep spring-security-crypto
```
