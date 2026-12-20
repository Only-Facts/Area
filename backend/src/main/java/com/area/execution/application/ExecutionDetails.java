package com.area.execution.application;

import com.area.execution.domain.Execution;
import com.area.execution.domain.ReactionResult;
import java.util.List;

public record ExecutionDetails(Execution execution, List<ReactionResult> reactions) {
}
