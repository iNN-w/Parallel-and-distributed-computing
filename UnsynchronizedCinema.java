package parallel.project;

import java.util.*;

public class UnsynchronizedCinema_chat2
{
    // Represents the ticket system WITHOUT synchronization
    static class TicketSystem
    {
        // Shared resources (NOT protected!)
        int availableSeats;
        int totalBooked = 0;

        // Used to artificially simulate deadlock
        Object lockA = new Object();
        Object lockB = new Object();

        public TicketSystem(int seats)
        { availableSeats = seats; }

        // ❌ UNSYNCHRONIZED booking method
        // This method contains race conditions and possible double booking
        public void bookSeat(int quantity)
        {
            String user = Thread.currentThread().getName();
            System.out.println(user + " is TRYING to book " + quantity + " seat\s");

            // Simulate processing delay (increases race condition)
            try
            { Thread.sleep(50); }
            catch (Exception e){}

            // ❌ Race Condition: two threads may read the same availableSeats
            if (availableSeats >= quantity)
            {
                // ❌ Simulated Deadlock
                if (user.equals("Customer-1"))
                {
                    synchronized (lockA)
                    {
                        try { Thread.sleep(50); }
                        catch (Exception e) {}
                        
                        synchronized (lockB)
                        { System.out.println(user + " acquired locks A → B"); }
                    }
                }
                else
                {
                    synchronized (lockB)
                    {
                        try { Thread.sleep(50); }
                        catch (Exception e) {}
                        
                        synchronized (lockA)
                        { System.out.println(user + " acquired locks B → A"); }
                    }
                }

                // ❌ More delay → increases risk of overbooking
                try
                { Thread.sleep(100); }
                catch (Exception e)
                {}

                // ❌ Overbooking happens here if two threads modified availableSeats simultaneously
                availableSeats -= quantity;
                totalBooked += quantity;

                System.out.println("✓ " + user + " BOOKED " + quantity + " seat(s) | Remaining = " + availableSeats);
            }
            else
            {
                // ❌ Starvation Effect: some threads always get denied
                System.out.println("✗ " + user + " FAILED — Not enough seats!");
            }
        }
        
        public int getRemaining()
        { return availableSeats; }
        
        public int getTotalBooked()
        { return totalBooked; }
    }

    public static void main(String[] args) throws InterruptedException
    {
        TicketSystem system = new TicketSystem(3);

        // Multiple customer threads to create concurrency issues
        Thread t1 = new Thread(() -> system.bookSeat(2), "Customer 1");
        Thread t2 = new Thread(() -> system.bookSeat(2), "Customer 2");
        Thread t3 = new Thread(() -> system.bookSeat(1), "Customer 3"); // often starves

        t1.start();
        t2.start();
        t3.start();

        t1.join();
        t2.join();
        t3.join();

        // Final report shows problems
        System.out.println("\n=== FINAL UNSYNCHRONIZED REPORT ===");
        System.out.println("Total Booked = " + system.getTotalBooked());
        System.out.println("Remaining    = " + system.getRemaining());

        if (system.getRemaining() < 0) System.out.println("⚠️ OVERBOOKING DETECTED!");
        System.out.println("===================================");
    }
}