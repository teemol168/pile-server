package com.anbei.pile.constant;
/**
 * 用户登录错误描述
 * @author wtg
 *
 */
public enum UserError{
	
	SUCCESS(0,"SUCCESS"),
	ERROR_PWD(10001,"用户名或密码错误"),
	ERROR_NOT_REGST(10002,"用户未注册"),
	ERROR_THIRD_ID(10003,"第三方ID对应用户不存在"),
	ERROR_NEED_USER_ID(10004,"需要传递用户id"),
	ERROR_NEED_USER_NICKNAME(10005,"需要用户昵称"),
	ERROR_NO_SUCH_USER(10006,"没有查找到相关用户"),
	ERROR_NEED_PWD(10007,"用户密码不能为空"),
	ERROR_REG_USER_EXIST(10008,"手机号已注册"),
	ERROR_REG_AUTH(10009,"微信认证失败"),
	ERROR_SET_USER_HEADIMG(10010,"设置用户头像失败"),
	ERROR_OSTYPE_NOTSUPPORT(10011,"不支持该系统类型"),
	ERROR_ARTICLE_NOT_EXIST(10012,"到底啦，请往回走"),

	ERROR_USER_AUTH(19999,"请登录"),
	ERROR_USER_AUTH_EXPIRED(19998,"请重新登录"),
	ERROR_NO_PAYED(19997,"高质量内容，需订阅才可看"),
	ERROR_VAIL_CODE(19996,"验证码错误或过期"),
	ERROR_GEN_VAIL_CODE(19995,"生成验证码失败"),


	ERROR_GEN_PREPAYID(10101,"生成微信预支付订单失败"),
	ERROR_WX_PAYTOSALER(10102,"系统支付货款失败"),
	ERROR_DEL_VIDEO(10012,"删除视频失败"),

	ERROR_EMPTY_FILE(40010, "上传文件不能为空"),
	ERROR_FILE_TOO_LARGE(40011, "文件大小超过5MB限制"),
	 ERROR_INVALID_FILE_TYPE(40012, "仅支持jpg/png/gif/webp格式");

	UserError(int errorCode,String errorDesc){
		this.errorCode = errorCode;
		this.errorDesc = errorDesc;
	}
	
	private int errorCode;
	
	private String errorDesc;

	public int getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(int errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorDesc() {
		return errorDesc;
	}

	public void setErrorDesc(String errorDesc) {
		this.errorDesc = errorDesc;
	}
	
	
	
	
}
