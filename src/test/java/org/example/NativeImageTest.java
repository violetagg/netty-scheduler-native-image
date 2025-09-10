package org.example;

import io.netty.channel.nio.NioEventLoopGroup;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

class NativeImageTest {
	static final Logger log = LoggerFactory.getLogger(NativeImageTest.class);

	@Test
	void test() throws Exception {
		NioEventLoopGroup workerGroup = new NioEventLoopGroup();

		Thread outThread = new Thread(() -> {
			long start = System.nanoTime();
			for (int i = 0; i < 1000; i++) {
				log.info("start out test round: {}", i);
				int finalI = i;
				long finalStartRoundTime = System.nanoTime();

				workerGroup.schedule(() -> {
					long currentTime = System.nanoTime();
					log.error(
							"\nRuns out test round: {}" +
									"\nTime intervals is: {} ns" +
									"\nTotal time passed: {} s",
							finalI,
							currentTime - finalStartRoundTime,
							(currentTime - start) / 1_000_000_000
					);
				}, 5, TimeUnit.SECONDS);

				try {
					Thread.sleep(5000);
				} catch (InterruptedException e) {
					throw new RuntimeException(e);
				}
			}
		});
		outThread.start();

		CountDownLatch countDownLatch = new CountDownLatch(1);
		countDownLatch.await(30, TimeUnit.SECONDS);
	}
}
