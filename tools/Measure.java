import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TreeMap;
import pl.cebularz.games.fifteen.Board;
import pl.cebularz.games.fifteen.Layers;
import pl.cebularz.games.fifteen.Optimal;
import pl.cebularz.games.memory.Memory;
import pl.cebularz.games.memory.Mnemonist;
import pl.cebularz.games.runner.Runner;

/** The numbers of the readme: java -cp target/classes tools/Measure.java results.json */
class Measure {
    public static void main(String[] a) throws IOException {
        Locale.setDefault(Locale.ROOT);
        Random r = new Random(20250524);
        StringBuilder s = new StringBuilder("{\n");
        int bad = 0;
        for (int i = 0; i < 200_000; i++) if (!Board.fairShuffle(4, r).solvable()) bad++;
        s.append("  \"unsolvable_after_a_plain_shuffle\": ").append("%.4f".formatted(bad / 200_000.0)).append(",\n");

        long[] nodes = new long[3];
        int[] len = {0};
        for (int i = 0; i < 300; i++) {
            Board b = Board.shuffled(3, r);
            for (Optimal.Guide g : Optimal.Guide.values()) {
                Optimal.Result q = new Optimal(g).solve(b);
                nodes[g.ordinal()] += q.nodes();
                if (g == Optimal.Guide.MANHATTAN) len[0] += q.length();
            }
        }
        s.append("  \"eight_puzzle\": {\"boards\": 300, \"mean_length\": %.2f, \"mean_nodes\": {\"tiles\": %d, \"manhattan\": %d, \"manhattan_conflict\": %d}},\n"
            .formatted(len[0] / 300.0, nodes[0] / 300, nodes[1] / 300, nodes[2] / 300));

        // four by four: positions sorted by the length of their shortest solution
        TreeMap<Integer, List<long[]>> by = new TreeMap<>();
        for (int i = 0; i < 1500; i++) {
            Board b = Board.solved(4);
            int before = -1;
            for (int k = 8 + r.nextInt(70); k > 0; k--) {
                List<Integer> m = new ArrayList<>(b.movable());
                m.remove(Integer.valueOf(before));
                before = b.hole();
                b = b.slide(m.get(r.nextInt(m.size())));
            }
            Optimal.Result best = new Optimal(Optimal.Guide.MANHATTAN_CONFLICT, 4_000_000).solve(b);
            if (best == null || best.length() > 44 || best.length() < 8) continue;
            Optimal.Result mid = new Optimal(Optimal.Guide.MANHATTAN, 8_000_000).solve(b);
            Optimal.Result simple = best.length() > 22 ? null : new Optimal(Optimal.Guide.TILES, 8_000_000).solve(b);
            by.computeIfAbsent(best.length() / 4 * 4, k -> new ArrayList<>()).add(new long[]{best.nodes(), mid == null ? -1 : mid.nodes(), simple == null ? -1 : simple.nodes()});
        }
        s.append("  \"fifteen_nodes_by_length\": [\n");
        List<String> rows = new ArrayList<>();
        by.forEach((k, v) -> rows.add("    {\"from\": %d, \"boards\": %d, \"manhattan_conflict\": %s, \"manhattan\": %s, \"tiles\": %s}".formatted(k, v.size(), mean(v, 0), mean(v, 1), mean(v, 2))));
        s.append(String.join(",\n", rows)).append("\n  ],\n");

        for (int n = 4; n <= 6; n++) {
            long moves = 0, t = System.nanoTime();
            for (int i = 0; i < 300; i++) moves += Layers.solve(Board.shuffled(n, r)).size();
            s.append("  \"layers_%d\": {\"mean_moves\": %.1f, \"mean_ms\": %.2f},\n".formatted(n, moves / 300.0, (System.nanoTime() - t) / 300e6));
        }
        long turns = 0;
        for (int i = 0; i < 50_000; i++) turns += Mnemonist.play(new Memory(12, r));
        s.append("  \"memory_12_pairs_mean_turns\": ").append("%.2f".formatted(turns / 50_000.0)).append(",\n");
        long boxes = 0, shortest = Long.MAX_VALUE;
        for (int i = 0; i < 50; i++) {
            Runner q = new Runner(new Random(i));
            while (!q.over() && q.steps() < 216_000) { if (q.shouldJump()) q.jump(); q.step(300); }
            boxes += q.jumped();
            shortest = Math.min(shortest, q.steps());
        }
        s.append("  \"runner_bot\": {\"games\": 50, \"shortest_minutes\": %.1f, \"mean_boxes\": %d}\n}\n".formatted(shortest / 3600.0, boxes / 50));
        Files.writeString(Path.of(a[0]), s);
        System.out.print(s);
    }

    private static String mean(List<long[]> v, int i) {
        long sum = 0;
        for (long[] q : v) { if (q[i] < 0) return "null"; sum += q[i]; }
        return String.valueOf(sum / v.size());
    }
}
