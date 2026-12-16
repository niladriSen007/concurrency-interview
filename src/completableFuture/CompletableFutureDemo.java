package completableFuture;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

class OrderResponse {

    String orderId;
    String userId;
    String address;

    public OrderResponse(String orderId, String userId, String address) {
        this.orderId = orderId;
        this.userId = userId;
        this.address = address;
    }
}

class UserResponse {

    String userId;
    String userName;

    public UserResponse(String userId, String userName) {
        this.userId = userId;
        this.userName = userName;
    }
}

class Address {

    String city;

    Address(String city) {
        this.city = city;
    }

    public String getCity() {
        return this.city;
    }
}

class ThenCompose {

    // When Next asynchronous step is dependent on the result of previous asynchronous step
    // And all the steps are Asynchronous

    public CompletableFuture<UserResponse> fetchUser(String userId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                System.out.println("Fetching user data...");
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
            return new UserResponse(userId, "Niladri");
        });
    }

    public CompletableFuture<Address> fetchAddress(UserResponse user) {
        return CompletableFuture.supplyAsync(() -> {
            return new Address("Kolkata");
        });
    }

    public CompletableFuture<Address> shipping(String userId) {
        return fetchUser(userId).thenCompose(user -> fetchAddress(user));
    }
}

class ThenCombine {

    // Two asynchronous operations are independent of each other, and you want to combine their results after both complete.
    public CompletableFuture<String> fetchUser() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {}
            return "Niladri";
        });
    }

    public CompletableFuture<String> fetchProduct() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {}
            return "Iphone";
        });
    }

    public CompletableFuture<String> fetchOrder() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000);
            } catch (InterruptedException e) {}
            return "Order 1";
        });
    }
}

public class CompletableFutureDemo {

    static void main() throws ExecutionException, InterruptedException {
        // CompletableFuture<String> productDetails = CompletableFuture.supplyAsync(() -> {
        //     try {
        //         Thread.sleep(2000);
        //     } catch (InterruptedException e) {
        //         throw new IllegalStateException(e);
        //     } finally {
        //         System.out.println(Thread.currentThread().getName());
        //     }
        //     return "Notebook | $4.99 | In stock";
        // });

        // System.out.println("Submitted, doing other work...");
        // // Imagine other work here

        // CompletableFuture<Void> voidCompletableFuture =
        //         productDetails.thenApply(productName -> "Product: " + productName).thenAccept(System.out::println);

        // voidCompletableFuture.get(); // Wait for the CompletableFuture to complete
        // CompletableFuture<String> cf = CompletableFuture.supplyAsync(
        //     () -> "hello"
        // ).thenApply(s -> s.toUpperCase());
        // System.out.println(cf);

        // ThenCompose tc = new ThenCompose();
        // tc.shipping("1")
        //     .thenAccept(address ->
        //         System.out.println("Shipping address is: " + address.getCity())
        //     )
        //     .join();

        ThenCombine tcb = new ThenCombine();
        System.out.println("Start time" + LocalDateTime.now());
        CompletableFuture<String> userFuture = tcb.fetchUser();
        CompletableFuture<String> productFuture = tcb.fetchProduct();
        CompletableFuture<String> orderFuture = tcb.fetchOrder();

        userFuture
            .thenCombine(productFuture, (user, product) -> {
                return user + " wants " + product;
            })
            .thenCombine(orderFuture, (res, order) -> {
                return res + " Coming in " + order;
            })
            .thenAccept(result -> System.out.println(result))
            .join();
        System.out.println("End time" + LocalDateTime.now());
    }
}
