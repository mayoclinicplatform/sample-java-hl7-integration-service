// package com.samplesolutiondev.sample_solution_dev.config;

// import org.springframework.boot.context.properties.ConfigurationProperties;
// import org.springframework.context.annotation.Configuration;

// @Configuration
// @ConfigurationProperties(prefix = "pubsub")
// public class PubSubConfig {
    
//     private Subscription subscription = new Subscription();
    
//     public Subscription getSubscription() {
//         return subscription;
//     }
    
//     public void setSubscription(Subscription subscription) {
//         this.subscription = subscription;
//     }
    
//     public static class Subscription {
//         private String name = "your-subscription-name";
        
//         public String getName() {
//             return name;
//         }
        
//         public void setName(String name) {
//             this.name = name;
//         }
//     }
// }