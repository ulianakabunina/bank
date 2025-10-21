import java.util.Random;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

class CuteAccount {
    private double balance;
    private final Lock lock = new ReentrantLock();

    public CuteAccount(double startBalance) {
        this.balance = startBalance;
    }

    public void putMoney(double amount) {
        lock.lock();
        try {
            balance += amount;
            System.out.println("💖 Положили денежек: +" + amount + " руб. | Теперь на счетике: " + balance + " руб.");
        } finally {
            lock.unlock();
        }
    }

    public void getMoney(double amount) {
        lock.lock();
        try {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("🎀 Забрали денежки: -" + amount + " руб. | Осталось: " + balance + " руб.");
            } else {
                System.out.println("😔 Нельзя забрать " + amount + " руб. - на счете только " + balance + " руб.");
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

    public boolean hasEnoughMoney(double amount) {
        lock.lock();
        try {
            return balance >= amount;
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
            System.out.println("🧚‍♀️ Феечка денег завершила свою работу!");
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

        System.out.println("🌸 Начальный баланс: " + myAccount.checkBalance() + " руб.");
        System.out.println("🌸 Хочу забрать " + wishAmount + " руб. когда накопится!");

        fairy.start();

        try {
            fairy.join();

            double finalBalance = myAccount.checkBalance();
            System.out.println("💰 Итоговый баланс после работы феи: " + finalBalance + " руб.");

            if (finalBalance >= wishAmount) {
                myAccount.getMoney(wishAmount);
                System.out.println("🎉 Ура! Забрали " + wishAmount + " руб. как и мечтали!");

                double remaining = myAccount.checkBalance();
                if (remaining > 0) {
                    myAccount.getMoney(remaining);
                    System.out.println("💫 И забрали остаточки: " + remaining + " руб.");
                }
            } else {
                System.out.println("😔 К сожалению, не накопилось " + wishAmount + " руб. Максимум: " + finalBalance + " руб.");
                myAccount.getMoney(finalBalance);
            }

            System.out.println("🏦 Финальный баланс: " + myAccount.checkBalance() + " руб.");

        } catch (InterruptedException e) {
            System.out.println("🌈 Мечты прерваны...");
            Thread.currentThread().interrupt();
        }
    }
}