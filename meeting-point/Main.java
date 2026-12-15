import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] strings = scanner.nextLine().strip().split("\\s+");
        int size = Integer.parseInt(strings[0]);
        int edges = Integer.parseInt(strings[1]);
        if (size < 1 || edges < 0) {
            throw new IllegalArgumentException("Enter a positive vertex count and a nonnegative edge count.");
        }
        Graph graph = new Graph(size);
        String[] nodes = scanner.nextLine().strip().split("\\s+");
        if (nodes.length != size) {
            throw new IllegalArgumentException("The vertex count must match the number of labels.");
        }
        int startNode = Integer.parseInt(nodes[0]);

        graph.addNodes(nodes);

        for (int i = 0; i < edges; i++) {
            graph.addEdge(scanner.nextLine().strip().split("\\s+"));
        }

        graph.dijkstraForGraph(startNode);
        ArrayList<Node> dfs = graph.DFS(startNode);
        while (scanner.hasNext()) {
            String command = scanner.next();
            if (command.equals("test")) {
                printDFS(graph.DFS(startNode));
            }else if (command.equals("join")){
                graph.addAttend(scanner.next(), dfs);
                graph.showFairest(dfs);
            }else if (command.equals("left")) {
                graph.removeAttend(scanner.next());
                graph.showFairest(dfs);
            }
            else if (command.equals("exit")) {
                break;
            }
        }

    }

    public static void printDFS(ArrayList<Node> list) {
        for (Node temp : list) {
            System.out.print(temp.getNodeNumber() + " ");
        }
        System.out.println();
    }
}

class Graph {
    private NodeAdapter[] adjacencyList;
    private ArrayList<Node> attendees;

    public Graph(int size) {
        this.adjacencyList = new NodeAdapter[Hash.calculateSize(size)];
        for (int i = 0; i < adjacencyList.length; i++) {
            adjacencyList[i] = new NodeAdapter();
        }
        attendees = new ArrayList<>();
    }


    public void addNodes(String[] nodes) {
        for (String temp : nodes) {
            addNodeToList(Integer.parseInt(temp));
        }
    }

    private void addNodeToList(int nodeNumber) {
        int hash = Hash.hash(nodeNumber);
        if (findNode(hash, nodeNumber) != null) {
            throw new IllegalArgumentException("Duplicate vertex: " + nodeNumber);
        }
        Node node = new Node(nodeNumber);
        adjacencyList[hash].getNodes().add(node);
    }

    public ArrayList<Node> DFS(int start) {
        HashMap<Integer, Boolean> visited = new HashMap<Integer, Boolean>();
        for (NodeAdapter nodeAdapter : adjacencyList) {
            for (Node node : nodeAdapter.getNodes()) {
                visited.put(node.getNodeNumber(), false);
            }
        }
        ArrayList<Node> dfsResult = new ArrayList<>();
        DFSUtil(start, visited, dfsResult);
        return dfsResult;
    }

    private void DFSUtil(int start, HashMap<Integer, Boolean> visited, ArrayList<Node> result) {
        visited.put(start, true);
        Node node = findNode(Hash.hash(start), start);
        result.add(node);
        for (Edge edge : node.getEdges()) {
            if (!visited.get(edge.getEnd())) {
                DFSUtil(edge.getEnd(), visited, result);
            }
        }

    }


    public void addEdge(String[] data) {
        int first = Integer.parseInt(data[0]);
        int end = Integer.parseInt(data[1]);
        int weight = Integer.parseInt(data[2]);
        if (weight < 0) {
            throw new IllegalArgumentException("Dijkstra's algorithm requires nonnegative edge weights.");
        }
        addEdgeToBothNodes(first, end, weight);
        addEdgeToBothNodes(end, first, weight);
    }

    private void addEdgeToBothNodes(int first, int end, int weight) {
        int hashFirst = Hash.hash(first);
        Node temp = findNode(hashFirst, first);
        if (temp == null) {
            throw new IllegalArgumentException("Unknown vertex: " + first);
        }
        temp.addNewEdge(end, weight);
    }

    public Node findNode(int hash, int first) {
        NodeAdapter nodeAdapter = adjacencyList[hash];
        for (Node node : nodeAdapter.getNodes()) {
            if (node.getNodeNumber() == first) {
                return node;
            }
        }
        return null;
    }

    public void dijkstra(int startNode) {
        ArrayList<Node> nodes = DFS(startNode);
        Node curr = findNode(Hash.hash(startNode), startNode);
        DijkstraResultAdaptor[] dijkstraResultAdaptor = curr.getDijkstraResult();
        HashMap<Integer, Boolean> visited = new HashMap<>();
        for (Node n : nodes) {
            dijkstraResultAdaptor[Hash.hash(n.getNodeNumber())].addPair(new Pair(n.getNodeNumber(), Long.MAX_VALUE));
            visited.put(n.getNodeNumber(), false);
        }
        dijkstraResultAdaptor[Hash.hash(curr.getNodeNumber())].findPair(curr.getNodeNumber()).setValue(0);
        visited.put(curr.getNodeNumber(), true);
        for (Edge e : curr.getEdges()) {
            Pair distance = dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd());
            distance.setValue(Math.min(distance.getValue(), e.getWeight()));
        }

        for (int i = 0; i < nodes.size() - 1; i++) {
            int minimumNode = curr.minimum(visited);
            visited.put(minimumNode,true);
            Node node = findNode(Hash.hash(minimumNode),minimumNode);
            long weight = dijkstraResultAdaptor[Hash.hash(minimumNode)].findPair(minimumNode).getValue();
            for (Edge e:node.getEdges()) {
                int connector = e.getWeight();
                if (connector + weight < dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd()).getValue()){
                    dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd()).setValue(connector + weight);
                }
            }
        }

    }

    public void dijkstraForGraph(int startNode){
        for (Node n:DFS(startNode)) {
            dijkstra(n.getNodeNumber());
        }
    }


    public void addAttend(String nodeNumber, List<Node> reachable) {
        int number = Integer.parseInt(nodeNumber);
        Node node = findNode(Hash.hash(number), number);
        if (reachable.contains(node) && !attendees.contains(node)) {
            attendees.add(node);
        }
    }

    public void removeAttend(String nodeNumber) {
        int number = Integer.parseInt(nodeNumber);
        attendees.remove(findNode(Hash.hash(number), number));
    }

    private long distanceFrom(Node attendee, Node candidate) {
        int nodeNumber = candidate.getNodeNumber();
        return attendee.getDijkstraResult()[Hash.hash(nodeNumber)].findPair(nodeNumber).getValue();
    }

    private long calculateFairness(Node candidate) {
        long difference = 0;
        for (int i = 0; i < attendees.size(); i++) {
            long distance = distanceFrom(attendees.get(i), candidate);
            for (int j = i + 1; j < attendees.size(); j++) {
                difference += Math.abs(distance - distanceFrom(attendees.get(j), candidate));
            }
        }
        return difference;
    }

    public void showFairest(List<Node> reachable) {
        List<Integer> result = new ArrayList<>();
        long best = Long.MAX_VALUE;
        if (!attendees.isEmpty()) {
            for (Node node : reachable) {
                if (attendees.contains(node)) {
                    continue;
                }
                long score = calculateFairness(node);
                if (score < best) {
                    best = score;
                    result.clear();
                }
                if (score == best) {
                    result.add(node.getNodeNumber());
                }
            }
        }
        StringJoiner line = new StringJoiner(" ");
        for (int node : result) {
            line.add(Integer.toString(node));
        }
        System.out.println(line);
    }

}

class DijkstraResultAdaptor {
    private ArrayList<Pair> dijkstraResult;

    public DijkstraResultAdaptor() {
        this.dijkstraResult = new ArrayList<>();
    }

    public void addPair(Pair pair) {
        dijkstraResult.add(pair);
    }

    public Pair findPair(int nodeNumber) {
        for (int i = 0; i < dijkstraResult.size(); i++) {
            if (nodeNumber == dijkstraResult.get(i).getNodeNumber()) {
                return dijkstraResult.get(i);
            }
        }
        return null;
    }

    public ArrayList<Pair> getDijkstraResult() {
        return dijkstraResult;
    }
}

class Node {
    private int nodeNumber;
    private ArrayList<Edge> edges;
    private DijkstraResultAdaptor[] dijkstraResult;


    public Node(int nodeNumber) {
        this.nodeNumber = nodeNumber;
        this.edges = new ArrayList<>();
        this.dijkstraResult = new DijkstraResultAdaptor[Hash.size];
        for (int i = 0; i < Hash.size; i++) {
            dijkstraResult[i] = new DijkstraResultAdaptor();
        }
    }

    public void addNewEdge(int end, int weight) {
        edges.add(new Edge(end, weight));
    }

    public int getNodeNumber() {
        return nodeNumber;
    }

    public ArrayList<Edge> getEdges() {
        return edges;
    }

    public DijkstraResultAdaptor[] getDijkstraResult() {
        return dijkstraResult;
    }

    public int minimum(HashMap<Integer, Boolean> visited) {
        long temp = Long.MAX_VALUE;
        int nodeNumber = 0;
        for (DijkstraResultAdaptor Adapt : dijkstraResult) {
            for (Pair p : Adapt.getDijkstraResult()) {
                if (!visited.get(p.getNodeNumber()) && p.getValue() < temp) {
                    temp = p.getValue();
                    nodeNumber = p.getNodeNumber();
                }
            }
        }
        return nodeNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Node node = (Node) o;
        return nodeNumber == node.nodeNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodeNumber);
    }
}

class Edge {
    private int end;
    private int weight;

    public Edge(int end, int weight) {
        this.end = end;
        this.weight = weight;
    }

    public int getEnd() {
        return end;
    }

    public int getWeight() {
        return weight;
    }
}

class NodeAdapter {
    private LinkedList<Node> nodes;

    public NodeAdapter() {
        this.nodes = new LinkedList<>();
    }

    public LinkedList<Node> getNodes() {
        return nodes;
    }
}

class Pair {
    private int nodeNumber;
    private long value;

    public Pair(int nodeNumber, long value) {
        this.nodeNumber = nodeNumber;
        this.value = value;
    }

    public int getNodeNumber() {
        return nodeNumber;
    }

    public long getValue() {
        return value;
    }

    public void setNodeNumber(int nodeNumber) {
        this.nodeNumber = nodeNumber;
    }

    public void setValue(long value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pair pair = (Pair) o;
        return nodeNumber == pair.nodeNumber;
    }

    @Override
    public int hashCode() {
        return Objects.hash(nodeNumber);
    }
}
