package org.acivllas.morskoyboy.data;

public enum InvestmentPlan {
    SHORT(50, "Короткий", 30, 50),
    MEDIUM(51, "Средний", 60, 100),
    LONG(52, "Долгий", 90, 200);

    public final int action;
    public final String title;
    public final int minutes;
    public final int interest;

    InvestmentPlan(int action, String title, int minutes, int interest) {
        this.action = action;
        this.title = title;
        this.minutes = minutes;
        this.interest = interest;
    }

    public long payout(int amount) {
        return amount + (long) amount * interest / 100;
    }

    public static InvestmentPlan fromAction(int action) {
        for (InvestmentPlan plan : values()) {
            if (plan.action == action) return plan;
        }
        return null;
    }
}
