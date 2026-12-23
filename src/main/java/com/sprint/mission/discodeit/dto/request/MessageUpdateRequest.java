package com.sprint.mission.discodeit.dto.request;

import jakarta.validation.constraints.NotNull;

public record MessageUpdateRequest(
        @NotNull(message = "수정할 메시지 본문 값은 필수입니다.")
        String newContent
) {
}