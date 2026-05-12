package org.example.atoademo.edge;

import org.bsc.langgraph4j.action.EdgeAction;
import org.example.atoademo.state.SimpleState;

public class ConditionalEdge implements EdgeAction<SimpleState> {

    @Override
    public String apply(SimpleState state) {
        Boolean processed = state.getProcessed();
        if (processed != null && processed) {
            return "success";
        } else {
            return "failure";
        }
    }
}