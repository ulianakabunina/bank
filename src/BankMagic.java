import java.util.Random;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class CuteAccount {
    private double balance;
    private final Lock lock = new ReentrantLock();
    private final Condition moneyMagic = lock.newCondition();

    public CuteAccount(double startBalance) {
        this.balance = startBalance;
    }

    public void putMoney(double amount) {
        lock.lock();
        try {
            balance += amount;
            System.out.println("💖 Положили денежек: +" + amount + " руб. | Теперь на счетике: " + balance + " руб.");
            moneyMagic.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public void getMoney(double amount) {
        lock.lock();
        try {
            balance -= amount;
            System.out.println("🎀 Забрали денежки: -" + amount + " руб. | Осталось: " + balance + " руб.");
        } finally {
            lock.unlock();
        }
    }

    public void waitForDreamAmount(double dreamAmount) throws InterruptedException {
        lock.lock();
        try {
            while (balance < dreamAmount) {
                System.out.println("✨ Ждем-с... Нужно: " + dreamAmount + " руб., а пока есть: " + balance + " руб.");
                moneyMagic.await();
            }
        } finally {
            lock.unlock();
        }
    }

    public double checkBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }
}

class MoneyFairy extends Thread {
    private final CuteAccount account;
    private final Random random = new Random();
    private final int magicTimes;

    public MoneyFairy(CuteAccount account, int magicTimes) {
        this.account = account;
        this.magicTimes = magicTimes;
    }

    @Override
    public void run() {
        try {
            for (int i = 0; i < magicTimes; i++) {
                double amount = 100 + random.nextInt(901);
                account.putMoney(amount);
                Thread.sleep(500 + random.nextInt(1000));
            }
        } catch (InterruptedException e) {
            System.out.println("🧚‍♀️ Феечка денег улетела...");
            Thread.currentThread().interrupt();
        }
    }
}

public class BankMagic {
    public static void main(String[] args) {
        CuteAccount myAccount = new CuteAccount(500);
        double wishAmount = 3000;
        MoneyFairy fairy = new MoneyFairy(myAccount, 10);
        fairy.start();

        try {
            System.out.println("🌸 Хочу забрать " + wishAmount + " руб.!");
            myAccount.waitForDreamAmount(wishAmount);
            myAccount.getMoney(wishAmount);
            fairy.join();
            System.out.println("💫 Волшебный итог: " + myAccount.checkBalance() + " руб.");
        } catch (InterruptedException e) {
            System.out.println("🌈 Мечты прерваны...");
            Thread.currentThread().interrupt();
        }
    }
}