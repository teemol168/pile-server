package com.anbei.pile.constant;
/**
 * 系统级别错误信息描述 errorCode 6开头
 * @author wtg
 *
 */
public enum SystemError {

    SUCCESS(0, "SUCCESS"),
    ERROR_COLUMN_DELETE(70001, "删除栏目失败"),
    ERROR_COLUMN_ADD(70002, "添加栏目失败"),
    ERROR_ARTICLE_ADD(70003, "添加文章失败"),
    ERROR_ARTICLE_UPDATE(70004, "修改文章失败"),
    ERROR_ARTICLE_DELETE(70005, "删除文章失败"),
    ERROR_AUTHOR_ADU(70006, "作者增删改失败"),

    ERROR_RELAY_ADD(401, "同名且同名单的接龙已经存在"),

    ERROR_SYS_EXCEPTION(60001, "系统异常"),
    ERROR_NEW_MARQUEE(60002, "新增跑马灯失败"),
    ERROR_UPDATE_MARQUEE(60003, "更新跑马灯失败"),
    ERROR_DELETE_MARQUEE(60004, "删除跑马灯失败"),
    ERROR_UPDATE_AUDIO(60005, "更新语音失败"),
    ERROR_DELETE_AUDIO(60006, "删除语音失败"),
    ERROR_NEW_BANNER(60007, "新增轮播图片失败"),
    ERROR_UPDATE_BANNER(60008, "更新轮播图片失败"),
    ERROR_DELETE_BANNER(60009, "删除轮播图片失败"),
    ERROR_SIGN_OVERTIME(60010, "今天已经签过啦，请明天继续签到很快就可领股宠了"),
    ERROR_OSTYPE_NOTSUPPORT(60011, "不支持该系统类型"),
    ERROR_NO_BILL_PRODUCT(60012, "订单没有选择任何商品"),
    ERROR_BILL_RECORD(60013, "没有此订单记录"),
    ERROR_NO_STRATEGY(60014, "没有设置商品策略"),
    ERROR_UPDATE_PRODUCT(60015, "更新商品失败"),
    ERROR_GEN_PREPAYID(60016, "生成微信预支付订单失败"),
    ERROR_NO_PRODUCT_AUTH(60017, "鉴权没有商品参数"),
    ERROR_NO_USER_AUTH(60018, "鉴权没有用户参数"),
    ERROR_NEW_MSG(60030, "新增消息失败"),
    ERROR_SEND_MSG(60031, "发送消息失败"),
    ERROR_UPDATE_MSG(60032, "更新消息失败"),
    ERROR_DELETE_MSG(60033, "删除消息失败"),

    ERROR_HEART_ADD(60034, "添加分析内容失败，请重新添加"),
    ERROR_HEART_TEMPLATE_MSG(60035, "通知用户失败"),

    ERROR_WX_CODE_NOTEXIST(50001, "code不存在"),
    ERROR_WX_SESSION_NOTEXIST(50002, "session不存在"),
    ERROR_COMMON(40000, "报错了"),
    ERROR_WX_UNKNOW(50003, "未知错误"),
    ERROR_WX_SESSION_GET(50004, "获取session出错"),
    ERROR_WX_FILE_NULL(51005, "没有文件(file)信息"),
    ERROR_WX_TOKEN_GET(51006, "获取token出错"),
    ERROR_ARMY_AUTH(900, "无权限");

	SystemError(int errorCode,String errorDesc){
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
