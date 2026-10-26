public class Main {
    public static void main(String[] args) {
        System.out.println("=== Chronos Nexus ===");
        System.out.println("Optimizimi i civilizimit ndëryjor");
        System.out.println();

        long fillimi = System.nanoTime();

        //ketu shtohet kodi per algoritmet mandej
        //koha e ekzekutimit edhe memoria e perdorur jane fillestare deri ketu

        long fundi = System.nanoTime();
        double ms = (fundi - fillimi) / 1_000_000.0;

        Runtime rt = Runtime.getRuntime();
        long memoriaMB = (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);

        System.out.println("Koha e ekzekutimit: " + ms + " ms");
        System.out.println("Memoria e përdorur: " + memoriaMB + " MB");
    }
}
