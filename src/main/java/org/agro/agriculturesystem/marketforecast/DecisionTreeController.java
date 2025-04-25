package org.agro.agriculturesystem.marketforecast;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DecisionTreeController {

    @GetMapping("/decision-tree")
    public String decisionTreePage() {
        return "decision-tree-explanation";
    }
}