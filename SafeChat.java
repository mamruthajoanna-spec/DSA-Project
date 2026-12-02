import java.util.*;

public class SafeChat {
    static class Message {
        String user, text;
        int time;
        Message(String user, int time, String text) {
            this.user = user; this.time = time; this.text = text;
        }
    }
    static class Result {
        String status, reason;
        Result(String status, String reason) {
            this.status = status; this.reason = reason;
        }
    }

    // Hashing and counting
    static Set<String> banned = new HashSet<>();
    static Map<String, Integer> userCounts = new HashMap<>();
    // Memoisation cache for repeated message-content checks
    static Map<String, String> cache = new HashMap<>();
    static final int SPAM_LIMIT = 3;

    public static void main(String[] args) {
        banned.add("badword");
        banned.add("freemoney");
        banned.add("clickhere");

        // Fixed demo input. Replace with the exact course LCG data generator.
        List<Message> messages = Arrays.asList(
            new Message("alex", 1, "Hello everyone!"),
            new Message("sam", 2, "Get FREE MONEY now!!!"),
            new Message("alex", 3, "How is everyone doing?"),
            new Message("sam", 4, "Click here for a prize"),
            new Message("sam", 5, "Another message from me"),
            new Message("ria", 6, "This is a normal message."),
            new Message("ria", 7, "b a d w o r d")
        );

        int allowed = 0, flagged = 0, blocked = 0;
        List<String> flaggedUsers = new ArrayList<>();

        System.out.println("===== SAFECHAT: MESSAGE MODERATION =====");
        for (Message m : messages) {
            Result r = moderate(m);
            System.out.println("\nUser: " + m.user + " | Time: " + m.time);
            System.out.println("Message: " + m.text);
            System.out.println("Status: " + r.status + " | Reason: " + r.reason);

            if (r.status.equals("ALLOW")) allowed++;
            else if (r.status.equals("FLAG")) flagged++;
            else blocked++;

            if (!r.status.equals("ALLOW") && !flaggedUsers.contains(m.user))
                flaggedUsers.add(m.user);
        }

        Collections.sort(flaggedUsers);
        System.out.println("\n===== SUMMARY =====");
        System.out.println("Allowed: " + allowed + " | Flagged: " + flagged
                + " | Blocked: " + blocked);
        System.out.println("Flagged users: " + flaggedUsers);
        System.out.println("User message counts: " + userCounts);

        String searchName = "sam";
        int index = binarySearch(flaggedUsers, searchName);
        System.out.println(searchName + (index >= 0
                ? " found in flag list." : " not found in flag list."));
    }

    static Result moderate(Message m) {
        int count = userCounts.getOrDefault(m.user, 0) + 1;
        userCounts.put(m.user, count);

        String clean = normalise(m.text);
        String phraseResult;
        if (cache.containsKey(clean)) {
            phraseResult = cache.get(clean);
        } else {
            phraseResult = checkBannedPhrases(clean);
            cache.put(clean, phraseResult);
        }

        if (!phraseResult.equals("No banned phrase found"))
            return new Result("BLOCK", phraseResult);
        if (count > SPAM_LIMIT)
            return new Result("FLAG", "User exceeded message-count limit");
        if (!balancedBrackets(m.text))
            return new Result("FLAG", "Unbalanced brackets detected");

        return new Result("ALLOW", "No moderation rule matched");
    }

    // Two-pointer text normalisation: remove punctuation and collapse 3+ repeats.
    static String normalise(String input) {
        String lower = input.toLowerCase(Locale.ROOT);
        StringBuilder cleaned = new StringBuilder();
        for (int i = 0; i < lower.length(); i++) {
            char c = lower.charAt(i);
            if (Character.isLetterOrDigit(c)) cleaned.append(c);
        }

        String s = cleaned.toString();
        StringBuilder out = new StringBuilder();
        int left = 0;
        while (left < s.length()) {
            char c = s.charAt(left);
            int right = left + 1;
            while (right < s.length() && s.charAt(right) == c) right++;
            int run = right - left;
            int keep = run >= 3 ? 1 : run;
            for (int k = 0; k < keep; k++) out.append(c);
            left = right;
        }
        return out.toString();
    }

    static String checkBannedPhrases(String text) {
        for (String phrase : banned) {
            if (kmpSearch(text, phrase))
                return "Banned phrase detected: " + phrase;
        }
        return "No banned phrase found";
    }

    // KMP pattern matching
    static boolean kmpSearch(String text, String pattern) {
        int[] lps = buildLPS(pattern);
        int i = 0, j = 0;
        while (i < text.length()) {
            if (text.charAt(i) == pattern.charAt(j)) {
                i++; j++;
                if (j == pattern.length()) return true;
            } else if (j > 0) {
                j = lps[j - 1];
            } else {
                i++;
            }
        }
        return false;
    }

    static int[] buildLPS(String p) {
        int[] lps = new int[p.length()];
        int len = 0, i = 1;
        while (i < p.length()) {
            if (p.charAt(i) == p.charAt(len)) {
                lps[i++] = ++len;
            } else if (len > 0) {
                len = lps[len - 1];
            } else {
                lps[i++] = 0;
            }
        }
        return lps;
    }

    // Stack: verify balanced (), [] and {} characters.
    static boolean balancedBrackets(String text) {
        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '(' || c == '[' || c == '{') stack.push(c);
            else if (c == ')' || c == ']' || c == '}') {
                if (stack.empty()) return false;
                char open = stack.pop();
                if (!((open == '(' && c == ')') || (open == '[' && c == ']')
                        || (open == '{' && c == '}'))) return false;
            }
        }
        return stack.empty();
    }

    // Binary search on a sorted list
    static int binarySearch(List<String> list, String target) {
        int low = 0, high = list.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = list.get(mid).compareTo(target);
            if (cmp == 0) return mid;
            if (cmp < 0) low = mid + 1;
            else high = mid - 1;
        }
        return -1;
    }
}
