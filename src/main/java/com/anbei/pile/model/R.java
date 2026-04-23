package com.anbei.pile.model;

import com.anbei.pile.constant.SystemError;
import com.anbei.pile.constant.UserError;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 返回给客户端的对象
 * @author shuzhong
 *
 */

@Data
@Accessors(chain = true)
public class R {

	private Integer code;

	private String msg = "";

	private Object data;

	public static R ok(){
		R r = new R();
		r.setCode(0);
		r.setMsg("成功");
		return r;
	}

	public static R error(){
		R r = new R();
		r.setCode(-1);
		r.setMsg("失败");
		return r;
	}
	public R(UserError error, Object data){
		this.code = error.getErrorCode();
		this.msg = error.getErrorDesc();
		this.data = data;
	}
	
	public R(UserError error){
		this.code = error.getErrorCode();
		this.msg = error.getErrorDesc();
	}
	
	public R(SystemError error){
		this.code = error.getErrorCode();
		this.msg = error.getErrorDesc();
	}

	public R(SystemError error, Object data){
		this.code = error.getErrorCode();
		this.msg = error.getErrorDesc();
		this.data = data;
	}
	
	
	public R(int code, Object data, String msg){
		this.code = code;
		this.msg = msg;
		this.data = data;
	}
	
	public R(int code, Object data){
		this.code = code;
		this.data = data;
	}

	public R(){
	}
}
