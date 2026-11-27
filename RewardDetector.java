package com.efar.autoreward;

import android.view.accessibility.AccessibilityNodeInfo;
import java.util.regex.Pattern;

public class RewardDetector {

    private static final Pattern REWARD_PATTERN =
            Pattern.compile("\\b(3,?000|5,?000)\\b");

    public static boolean containsTargetReward(AccessibilityNodeInfo node) {
        if (node == null) return false;

        CharSequence text = node.getText();
        if (text != null && REWARD_PATTERN.matcher(text.toString()).find()) {
            return true;
        }

        CharSequence desc = node.getContentDescription();
        if (desc != null && REWARD_PATTERN.matcher(desc.toString()).find()) {
            return true;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            if (containsTargetReward(node.getChild(i))) {
                return true;
            }
        }
        return false;
    }

    public static AccessibilityNodeInfo findOkNode(AccessibilityNodeInfo node) {
        if (node == null) return null;

        CharSequence text = node.getText();
        if (text != null) {
            String t = text.toString().trim();
            if ("OK".equalsIgnoreCase(t) || "موافق".equals(t) || "حسناً".equals(t) || "حسنا".equals(t)) {
                return node;
            }
        }

        CharSequence desc = node.getContentDescription();
        if (desc != null) {
            String d = desc.toString().trim();
            if ("OK".equalsIgnoreCase(d) || "موافق".equals(d)) {
                return node;
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo found = findOkNode(node.getChild(i));
            if (found != null) {
                return found;
            }
        }
        return null;
    }
}
