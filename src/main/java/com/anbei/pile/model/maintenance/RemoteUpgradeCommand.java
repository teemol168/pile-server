package com.anbei.pile.model.maintenance;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/11/9 13:19
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteUpgradeCommand {

    @NotBlank(message = "桩编号不能为空")
    @Pattern(regexp = "\\d{14}", message = "桩编号必须为14位数字")
    private String pileCode;

    @NotNull(message = "桩型号不能为空")
    @Min(value = 1) @Max(value = 2)
    private Integer pileType; // 1=直流, 2=交流

    @NotNull(message = "桩功率不能为空")
    @Min(value = 0) @Max(value = 9999)
    private Integer pilePower; // kW

    @NotBlank(message = "升级服务器IP不能为空")
    @Pattern(regexp = "^\\d{1,3}(\\.\\d{1,3}){3}$", message = "IP格式错误")
    private String serverIp;

    @NotNull(message = "端口不能为空")
    @Min(1) @Max(65535)
    private Integer serverPort;

    @NotBlank(message = "用户名不能为空")
    @Size(max = 16)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(max = 16)
    private String password;

    @NotBlank(message = "文件路径不能为空")
    @Size(max = 32)
    private String filePath;

    @NotNull(message = "执行方式不能为空")
    @Min(1) @Max(2)
    private Integer execMode; // 1=立即执行, 2=空闲执行

    @NotNull(message = "超时时间不能为空")
    @Min(1) @Max(255)
    private Integer timeoutMinutes;
}