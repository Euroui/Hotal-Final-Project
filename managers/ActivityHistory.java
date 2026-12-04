package managers;

import java.util.Stack;

public class ActivityHistory {
    private final Stack<String> history = new Stack<>();

    public void recordActivity(String activity) {
        if (activity != null && !activity.isBlank()) history.push(activity);
    }

    public void viewLastActivity() {
        if (history.empty()) System.out.println("No activity recorded.");
        else System.out.println("Most recent activity: " + history.peek());
    }
    
    public void displayAll() {
        if (history.empty()) { System.out.println("No activity recorded."); return; }
        System.out.println("--- ACTIVITY HISTORY (Newest first) ---");
        for (int i = history.size() - 1; i >= 0; i--) System.out.println(history.get(i));
    }
}
