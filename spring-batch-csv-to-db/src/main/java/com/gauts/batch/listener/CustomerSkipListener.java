package com.gauts.batch.listener;

import com.gauts.batch.model.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.SkipListener;

/**
 * Records every row the step skips. Logged through a dedicated logger category
 * (rather than a hand-rolled file writer) so it stays correct under the
 * multi-threaded step without extra synchronization, and so ops can route
 * "com.gauts.batch.rejected" to its own appender/file in logback if desired.
 */
public class CustomerSkipListener implements SkipListener<Customer, Customer> {

    private static final Logger rejected = LoggerFactory.getLogger("com.gauts.batch.rejected");

    @Override
    public void onSkipInRead(Throwable t) {
        rejected.warn("Skipped unparsable row: {}", t.getMessage());
    }

    @Override
    public void onSkipInProcess(Customer item, Throwable t) {
        rejected.warn("Skipped row failing validation - customerId={}, reason={}",
                item.getCustomerId(), t.getMessage());
    }

    @Override
    public void onSkipInWrite(Customer item, Throwable t) {
        rejected.warn("Skipped row failing to write - customerId={}, reason={}",
                item.getCustomerId(), t.getMessage());
    }
}
