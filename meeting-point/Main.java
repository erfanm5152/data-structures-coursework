import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String[] strings = scanner.nextLine().split(" ");
        int size = Integer.parseInt(strings[0]);
        int edges = Integer.parseInt(strings[1]);
        Graph graph = new Graph(size);
        String[] nodes = scanner.nextLine().split(" ");
        int startNode = Integer.parseInt(nodes[0]);

        graph.addNodes(nodes);

        for (int i = 0; i < edges; i++) {
            graph.addEdge(scanner.nextLine().split(" "));
        }

        graph.dijkstraForGraph(startNode);
        ArrayList<Node> dfs = graph.DFS(startNode);
        while (true) {
            String command = scanner.next();
            if (command.equals("test")) {
                printDFS(graph.DFS(startNode));
            }else if (command.equals("join")){
                graph.addAttend(scanner.next());
                graph.showFairest(dfs,graph.findMinimumDistance(dfs));
            }else if (command.equals("left")) {
                graph.removeAttend(scanner.next());
                graph.showFairest(dfs,graph.findMinimumDistance(dfs));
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
    private int size;
    private NodeAdapter[] adjacencyList;
    private ArrayList<Node> attendees;

    public Graph(int size) {
        this.size = size;
        this.adjacencyList = new NodeAdapter[Hash.calculateSize(size)];
        for (int i = 0; i < size; i++) {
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
        Node node = new Node(nodeNumber);
        int hash = Hash.hash(nodeNumber);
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
        addEdgeToBothNodes(first, end, weight);
        addEdgeToBothNodes(end, first, weight);
    }

    private void addEdgeToBothNodes(int first, int end, int weight) {
        int hashFirst = Hash.hash(first);
        Node temp = findNode(hashFirst, first);
        temp.addNewEdge(end, weight);
    }

    public Node findNode(int hash, int first) {
        NodeAdapter nodeAdapter = adjacencyList[hash];
        Node temp = null;
        for (int i = 0; i < nodeAdapter.getNodes().size(); i++) {
            temp = nodeAdapter.getNodes().get(i);
            if (temp.getNodeNumber() == first) {
                break;
            }
        }
        return temp;
    }

    public void dijkstra(int startNode) {
        ArrayList<Node> nodes = DFS(startNode);
        Node curr = findNode(Hash.hash(startNode), startNode);
        DijkstraResultAdaptor[] dijkstraResultAdaptor = curr.getDijkstraResult();
        HashMap<Integer, Boolean> visited = new HashMap<>();
        for (Node n : nodes) {
            dijkstraResultAdaptor[Hash.hash(n.getNodeNumber())].addPair(new Pair(n.getNodeNumber(), Integer.MAX_VALUE));
            visited.put(n.getNodeNumber(), false);
        }
        dijkstraResultAdaptor[Hash.hash(curr.getNodeNumber())].findPair(curr.getNodeNumber()).setValue(0);
        visited.put(curr.getNodeNumber(), true);
        for (Edge e : curr.getEdges()) {
            dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd()).setValue(e.getWeight());
        }

        for (int i = 0; i < size-1; i++) {
            int minimumNode = curr.minimum(visited);
            visited.put(minimumNode,true);
            Node node = findNode(Hash.hash(minimumNode),minimumNode);
            int weight = dijkstraResultAdaptor[Hash.hash(minimumNode)].findPair(minimumNode).getValue();
            for (Edge e:node.getEdges()) {
                int connector = e.getWeight();
                if (connector+weight < dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd()).getValue()){
                    dijkstraResultAdaptor[Hash.hash(e.getEnd())].findPair(e.getEnd()).setValue(connector+weight);
                }
            }
        }

    }

    public void dijkstraForGraph(int startNode){
        for (Node n:DFS(startNode)) {
            dijkstra(n.getNodeNumber());
        }
    }

    public void addAttend(String nodeNumber){
        int temp = Integer.parseInt(nodeNumber);
        attendees.add(findNode(Hash.hash(temp),temp));
    }
    public void removeAttend(String nodeNumber){
        int temp = Integer.parseInt(nodeNumber);
        attendees.remove(findNode(Hash.hash(temp), temp));
    }

    public float calculateFairness(Node node){
        int i = 0;
        int hash = Hash.hash(node.getNodeNumber());
        int nodeNumber = node.getNodeNumber();
        int temp = 0;
        while (i < attendees.size()){
            for (int j = i+1; j <attendees.size() ; j++) {
                temp += Math.abs(attendees.get(i).getDijkstraResult()[hash].findPair(nodeNumber).getValue()-
                        attendees.get(j).getDijkstraResult()[hash].findPair(nodeNumber).getValue());
            }
            i++;
        }
        return (float) temp/attendees.size();
    }

    public float findMinimumDistance(ArrayList<Node> dfs){
        float min = Float.MAX_VALUE;
        float temp = 0;
        for (Node n:dfs) {
            if (attendees.contains(n)){
                continue;
            }
            temp = calculateFairness(n);
            if (temp<min){
                min = temp;
            }
        }
        return min;
    }

    public void showFairest(ArrayList<Node> dfs,float min){
        for (Node n:dfs) {
            // Suppose it is not in full nodes of cafes
            if (attendees.contains(n)){
                continue;
            }
            if (calculateFairness(n) == min){
                System.out.print(n.getNodeNumber()+" ");
            }
        }
        System.out.println();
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
        int temp = Integer.MAX_VALUE;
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
    private int value;

    public Pair(int nodeNumber, int value) {
        this.nodeNumber = nodeNumber;
        this.value = value;
    }

    public int getNodeNumber() {
        return nodeNumber;
    }

    public int getValue() {
        return value;
    }

    public void setNodeNumber(int nodeNumber) {
        this.nodeNumber = nodeNumber;
    }

    public void setValue(int value) {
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
