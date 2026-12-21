## 编码规范
- 每个类都要有注释说明，模板为

  ```java
  /**
   * @author: hly
   * @date: 2026-01-01
   * @description: 
   **/
  ```

- 每个方法也有注释，模板为

  ```java
  /**
   * 根据用户 ID 查询用户信息。
   *
   * @param userId 用户 ID
   * @return 用户详细信息
   * @throws BizException 用户不存在时抛出
   */
  public User getUserById(Long userId) {
      // 业务逻辑
  }
  ```

- 