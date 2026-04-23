package com.anbei.pile.model;

import com.anbei.pile.constant.FrameType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shuzhong
 * @Description
 * @createTime 2025/10/21 21:00
 */

@Builder
@Data
@AllArgsConstructor   // 加这行！生成全参构造
@NoArgsConstructor    // 加这行！生成无参构造
public class Frame {
    private byte startFlag = FrameType.FRAME_START_FLAG;
    private byte length;
    private short sequence;
    private byte encryptFlag = FrameType.ENCRYPT_NONE;
    private byte frameType;
    private byte[] body;
    private short crc;
}