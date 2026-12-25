package com.hly.framework.web.exception;

import com.hly.framework.common.exception.BaseExceptionInterface;
import com.hly.framework.common.exception.BizException;
import com.hly.framework.common.response.Response;
import com.hly.framework.web.config.WebExceptionProperties;
import com.hly.framework.web.config.XiaohushuWebAutoConfiguration;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

/**
 * @author: hly
 * @date: 2026-12-25
 * @description: 公共全局异常处理器与服务前缀自动推导单元测试
 **/
class GlobalExceptionHandlerTests {

    /**
     * 独立装配 MockMvc 与带 AUTH 前缀的公共全局异常处理器。
     */
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ErrorController())
            .setControllerAdvice(new GlobalExceptionHandler("AUTH"))
            .build();

    /**
     * 验证合法请求体可以正常返回。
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
     * 验证空白昵称返回字段名、校验提示以及对应服务前缀的参数错误码。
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
                    .andExpect(jsonPath("$.message").value(GlobalExceptionHandler.PARAM_NOT_VALID_MESSAGE));
        }
    }

    /**
     * 验证业务异常保留自身错误码与提示信息。
     *
     * @throws Exception 模拟请求失败时抛出
     */
    @Test
    void preservesBusinessError() throws Exception {
        mvc.perform(get("/biz"))
                .andExpect(jsonPath("$.errorCode").value("AUTH-20001"))
                .andExpect(jsonPath("$.message").value("验证码错误"));
    }

    /**
     * 验证非法参数异常返回参数错误码及具体提示信息。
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
                .andExpect(jsonPath("$.message").value(GlobalExceptionHandler.SYSTEM_ERROR_MESSAGE));
    }

    /**
     * 验证自动配置能够按优先级推导服务错误码前缀。
     */
    @Test
    void resolvesServiceCodeFromPropertiesOrApplicationName() {
        WebExceptionProperties props = new WebExceptionProperties();
        MockEnvironment env = new MockEnvironment().withProperty("spring.application.name", "xiaohushu-oss");

        // 未显式配置时从 spring.application.name 末段推导
        assertThat(XiaohushuWebAutoConfiguration.resolveServiceCode(props, env)).isEqualTo("OSS");

        // 显式配置 serviceCode 时优先采用显式配置
        props.setServiceCode("file");
        assertThat(XiaohushuWebAutoConfiguration.resolveServiceCode(props, env)).isEqualTo("FILE");

        // 均未配置时回退为 SYS
        assertThat(XiaohushuWebAutoConfiguration.resolveServiceCode(new WebExceptionProperties(), new MockEnvironment()))
                .isEqualTo("SYS");
    }

    /**
     * @author: hly
     * @date: 2026-12-25
     * @description: 仅在测试中模拟参数校验、业务异常和系统异常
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
         */
        @GetMapping("/biz")
        public void businessError() {
            throw new BizException(new BaseExceptionInterface() {
                @Override
                public String getErrorCode() {
                    return "AUTH-20001";
                }

                @Override
                public String getErrorMessage() {
                    return "验证码错误";
                }
            });
        }

        /**
         * 模拟非法参数异常。
         */
        @GetMapping("/illegal-arg")
        public void illegalArgument() {
            throw new IllegalArgumentException("验证码不能为空");
        }

        /**
         * 模拟除零系统异常。
         */
        @GetMapping("/system")
        public void systemError() {
            throw new ArithmeticException("/ by zero");
        }
    }

    /**
     * @author: hly
     * @date: 2026-12-25
     * @description: 仅在单元测试中用于验证参数校验逻辑的请求体对象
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
