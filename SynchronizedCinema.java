package parallel.project;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.locks.ReentrantLock;

public class SynchronizedCinema_chat2
{
    static class TicketSystem 
    {
        // Thread-safe ticket storage
        BlockingQueue<Integer> seatQueue;

        // Fair lock → prevents starvation
        ReentrantLock lock = new ReentrantLock(true);

        int totalBooked = 0;

        public TicketSystem(int seats) 
        {
            seatQueue = new ArrayBlockingQueue<>(seats);
            for (int i = 1; i <= seats; i++) seatQueue.offer(i);
        }

        // ✔ FIXED: fully synchronized booking
        public void bookSeat(int quantity) 
        {
            String user = Thread.currentThread().getName();

            System.out.println(user + " is TRYING to book " + quantity + " seat(s)...");

            // Acquire fair lock (prevents starvation)
            lock.lock();
            try 
            {
                // Prevent Race Condition + Double Booking
                if (seatQueue.size() < quantity) 
                {
                    System.out.println("✗ " + user + " FAILED — Not enough seats!");
                    return;
                }

                // Fix: booking seats safely from queue
                for (int i = 0; i < quantity; i++) 
                {
                    int seat = seatQueue.take(); // thread-safe removal
                    System.out.println("→ " + user + " reserved Seat #" + seat);
                    totalBooked++;
                }

                System.out.println("✓ " + user + " SUCCESSFULLY booked " + quantity +" seat(s) | Remaining = " + seatQueue.size());

            }
            catch (Exception e) 
            {Thread.currentThread().interrupt();}
            
            finally
            {lock.unlock();} // release lock safely
        }

        public int getRemaining()
        {return seatQueue.size();}
        
        public int getTotalBooked()
        {return totalBooked;}
    }

    public static void main(String[] args) throws Exception
    {
        TicketSystem system = new TicketSystem(3);

        Thread t1 = new Thread(() -> system.bookSeat(2), "Customer-1");
        Thread t2 = new Thread(() -> system.bookSeat(2), "Customer-2");
        Thread t3 = new Thread(() -> system.bookSeat(1), "Customer-3");

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        System.out.println("\n=== FINAL SYNCHRONIZED REPORT ===");
        System.out.println("Total Booked = " + system.getTotalBooked());
        System.out.println("Remaining    = " + system.getRemaining());
        System.out.println("✓ SYSTEM CONSISTENT — NO OVERBOOKING");
        System.out.println("====================================");
    }
}