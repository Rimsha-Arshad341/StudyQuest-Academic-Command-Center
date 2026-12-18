package studyquest;

// Directed graph for study prerequisites (Algebra -> Calculus).
// It uses adjacency lists made of our own small linked nodes.
public class CustomGraph {

    private static class Edge {
        int to;
        Edge next;

        Edge(int to, Edge next) {
            this.to = to;
            this.next = next;
        }
    }

    private String[] names;
    private Edge[] lists;
    private int count;

    public CustomGraph(int capacity) {
        names = new String[capacity];
        lists = new Edge[capacity];
    }

    // add a topic if it is new, and return its number
    public int addTopic(String name) {
        int found = find(name);
        if (found >= 0) {
            return found;
        }
        if (count == names.length) {
            throw new IllegalStateException("Topic limit reached");
        }
        names[count] = name;
        count++;
        return count - 1;
    }

    // "before" must be studied before "after"
    public void addPrerequisite(String before, String after) {
        int a = addTopic(before);
        int b = addTopic(after);
        for (Edge e = lists[a]; e != null; e = e.next) {
            if (e.to == b) {
                return;     // this edge is already there
            }
        }
        lists[a] = new Edge(b, lists[a]);
    }

    // breadth first search, uses a queue made with an array
    public String[] bfs(String start) {
        int first = find(start);
        if (first < 0) {
            return new String[0];
        }
        boolean[] visited = new boolean[count];
        int[] queue = new int[count];
        int head = 0;
        int tail = 0;
        String[] order = new String[count];
        int n = 0;

        queue[tail++] = first;
        visited[first] = true;
        while (head < tail) {
            int current = queue[head++];
            order[n++] = names[current];
            for (Edge e = lists[current]; e != null; e = e.next) {
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    queue[tail++] = e.to;
                }
            }
        }
        return cut(order, n);
    }

    // depth first search, uses a stack made with an array
    public String[] dfs(String start) {
        int first = find(start);
        if (first < 0) {
            return new String[0];
        }
        boolean[] visited = new boolean[count];
        int[] stack = new int[count];
        int top = 0;
        String[] order = new String[count];
        int n = 0;

        stack[top++] = first;
        visited[first] = true;
        while (top > 0) {
            int current = stack[--top];
            order[n++] = names[current];
            for (Edge e = lists[current]; e != null; e = e.next) {
                if (!visited[e.to]) {
                    visited[e.to] = true;
                    stack[top++] = e.to;
                }
            }
        }
        return cut(order, n);
    }

    public int size() {
        return count;
    }

    public String[] topics() {
        return cut(names, count);
    }

    // look for a topic by name (ignore capital letters)
    private int find(String name) {
        for (int i = 0; i < count; i++) {
            if (names[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    // copy the first n values into a new array of exact size
    private String[] cut(String[] source, int n) {
        String[] result = new String[n];
        for (int i = 0; i < n; i++) {
            result[i] = source[i];
        }
        return result;
    }
}
