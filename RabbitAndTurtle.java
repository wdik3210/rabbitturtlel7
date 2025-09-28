class AnimalThread extends Thread {
    private String name;
    private int length;
    private static final int finish = 200;
    private static AnimalThread leader;

    public AnimalThread(String name, int priority) {
        this.name = name;
        this.length = 0;
        setPriority(priority);
    }

    @Override
    public void run() {
        System.out.println(name + " начинает гонку");
        while (length < finish) {
            int step = (int)(Math.random() * 5) + 1;
            length += step;
            if (length > finish) {
                length = finish;
            }
            System.out.println(name + ": " + length + " метров");
            updatePriorities();
            try {
                Thread.sleep(70);
            } catch (InterruptedException e) {
                System.out.println(name + " прерван");
                break;
            }
        }
        System.out.println(name + " Финишировал!");
    }
    private synchronized void updatePriorities() {
        AnimalThread currentLeader = getCurrentLeader();
        if (currentLeader != leader) {
            if (leader != null) {
                leader.setPriority(Thread.NORM_PRIORITY - 1);
                System.out.println(leader.name + " замедляется (приоритет: - " + leader.getPriority()+ ")");
            }
            leader = currentLeader;
            leader.setPriority(Thread.NORM_PRIORITY + 1);
            System.out.println(leader.name + " ускоряется (приоритет: + " + leader.getPriority() + ")");
        }
    }
    private synchronized AnimalThread getCurrentLeader() {
        Thread[] threads = new Thread[Thread.activeCount()];
        Thread.enumerate(threads);
        AnimalThread currentLeader = this;
        int maxlength = this.length;
        for (Thread thread : threads) {
            if (thread instanceof AnimalThread && thread != this) {
                AnimalThread other = (AnimalThread) thread;
                if (other.length > maxlength) {
                    maxlength = other.length;
                    currentLeader = other;
                } else if (other.length == maxlength && currentLeader == this) {
                    // При равенстве очков лидером становится текущий поток
                    currentLeader = this;
                }
            }
        }

        return currentLeader;
    }

    public int getDistance() {
        return length;
    }

    public String getAnimalName() {
        return name;
    }
}

public class RabbitAndTurtle {
    public static void main(String[] args) {
        System.out.println("Динамическое изменение приоритетов включено");
        System.out.println("Финишная линия: 200 метров\n");
        AnimalThread rabbit = new AnimalThread("Кролик", Thread.NORM_PRIORITY + 1);
        AnimalThread turtle = new AnimalThread("Черепаха", Thread.NORM_PRIORITY - 1);
        rabbit.start();
        turtle.start();
        
        try {
            rabbit.join();
            turtle.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("\nКонец гонки");
        
        if (rabbit.getDistance() == turtle.getDistance()) {
            System.out.println("Ничья");
        } else if (rabbit.getDistance() > turtle.getDistance()) {
            System.out.println("Победил кролик");
        } else {
            System.out.println("Победила черепаха");
        }
    }
}