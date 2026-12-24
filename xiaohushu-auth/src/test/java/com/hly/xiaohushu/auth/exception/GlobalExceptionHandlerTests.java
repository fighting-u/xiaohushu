package com.hly.xiaohushu.auth.exception;

import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.xiaohushu.auth.enums.ResponseCodeEnum;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * @author: hly
 * @date: 2026-12-22
 * @description: 独立验证认证接口的校验和异常响应，无需连接数据库。
 **/
class GlobalExceptionHandlerTests {

    /**
     * 独立装配 MockMvc 与全局异常处理器。
     */
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ErrorController())
            .setControllerAdvice(new GlobalExceptionHandler()).build();

    /**
     * 验证合法昵称可以正常返回。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void acceptsValidUser() throws Exception {
        mvc.perform(post("/test2").contentType(MediaType.APPLICATION_JSON).content("{\"nickName\":\"小狐书\"}"))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.nickName").value("小狐书"));
    }

    /**
     * 验证空白昵称返回字段名和校验提示。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void rejectsBlankNickname() throws Exception {
        mvc.perform(post("/test2").contentType(MediaType.APPLICATION_JSON).content("{\"nickName\":\"  \"}"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("AUTH-10001"))
                .andExpect(jsonPath("$.message").value("nickName 昵称不能为空"));
    }

    /**
     * 验证空请求体和错误 JSON 都归为参数错误。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void rejectsUnreadableBody() throws Exception {
        for (String body : new String[]{"", "{"}) {
            mvc.perform(post("/test2").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(jsonPath("$.errorCode").value("AUTH-10001"))
                    .andExpect(jsonPath("$.message").value("参数错误"));
        }
    }

    /**
     * 验证业务异常优先于通用异常处理。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void preservesBusinessError() throws Exception {
        mvc.perform(get("/biz"))
                .andExpect(jsonPath("$.errorCode").value("AUTH-10001"))
                .andExpect(jsonPath("$.message").value("参数错误"));
    }

    /**
     * 验证 Guava Preconditions 抛出的非法参数异常返回参数错误码及提示信息。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void handlesIllegalArgumentException() throws Exception {
        mvc.perform(get("/illegal-arg"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("AUTH-10001"))
                .andExpect(jsonPath("$.message").value("验证码不能为空"));
    }

    /**
     * 验证系统异常隐藏内部错误信息。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void hidesSystemError() throws Exception {
        mvc.perform(get("/system"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errorCode").value("AUTH-10000"))
                .andExpect(jsonPath("$.message").value(ResponseCodeEnum.SYSTEM_ERROR.getErrorMessage()));
    }

    /**
     * @author: hly
     * @date: 2026-12-22
     * @description: 仅在测试中模拟参数校验、业务异常和除零异常。
     **/
    @RestController
    static class ErrorController {

        /**
         * 模拟带参数校验的 POST 接口。
         *
         * @param user 待校验的用户信息
         * @return 校验通过后的用户信息
         */
        @PostMapping("/test2")
        public Response<TestUser> validateUser(@RequestBody @Validated TestUser user) {
            return Response.success(user);
        }

        /**
         * 模拟业务校验失败。
         *
         * @throws BizException 始终抛出参数错误
         */
        @GetMapping("/biz")
        public void businessError() {
            throw new BizException(ResponseCodeEnum.PARAM_NOT_VALID);
        }

        /**
         * 模拟 Guava Preconditions 参数校验失败。
         *
         * @throws IllegalArgumentException 始终抛出非法参数异常
         */
        @GetMapping("/illegal-arg")
        public void illegalArgument() {
            throw new IllegalArgumentException("验证码不能为空");
        }

        /**
         * 模拟除零异常。
         *
         * @throws ArithmeticException 始终抛出算术异常
         */
        @GetMapping("/system")
        public void systemError() {
            throw new ArithmeticException("/ by zero");
        }
    }

    /**
     * @author: hly
     * @date: 2026-12-24
     * @description: 仅在单元测试中用于验证参数校验逻辑的请求体对象。
     **/
    @Data
    static class TestUser {

        /**
         * 昵称，必填且不能只包含空白字符。
         */
        @NotBlank(message = "昵称不能为空")
        private String nickName;
    }
}
