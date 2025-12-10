import java.util.concurrent.*;
import java.util.Random;

public class ParallelMonteCarloPi {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        if (args.length != 1) {
            System.out.println("Usage: java ParallelMonteCarloPi <number_of_threads>");
            return;
        }

        int numThreads = Integer.parseInt(args[0]);
        long iterations = 1_000_000_000L; // кількість випадкових точок
        long iterationsPerThread = iterations / numThreads;

        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        Future<Long>[] results = new Future[numThreads];

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < numThreads; i++) {
            results[i] = executor.submit(() -> {
                Random rand = new Random();
                long insideCircle = 0;
                for (long j = 0; j < iterationsPerThread; j++) {
                    double x = rand.nextDouble();
                    double y = rand.nextDouble();
                    if (x * x + y * y <= 1.0) {
                        insideCircle++;
                    }
                }
                return insideCircle;
            });
        }

        long totalInsideCircle = 0;
        for (int i = 0; i < numThreads; i++) {
            totalInsideCircle += results[i].get();
        }

        executor.shutdown();

        double piEstimate = 4.0 * totalInsideCircle / iterations;
        long endTime = System.currentTimeMillis();

        System.out.printf("PI is %.5f\n", piEstimate);
        System.out.println("THREADS " + numThreads);
        System.out.println("ITERATIONS " + String.format("%,d", iterations));
        System.out.printf("TIME %.2fms\n", (endTime - startTime) * 1.0);
    }
}
