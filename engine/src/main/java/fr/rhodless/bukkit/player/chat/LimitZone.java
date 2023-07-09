package fr.rhodless.bukkit.player.chat;

import com.google.common.base.Preconditions;

public class LimitZone {

    private final long[] samples;

    private int latestSamplePos;

    public LimitZone(int maxSamples) {
        samples = new long[maxSamples];
    }

    public void add() {
        latestSamplePos = (latestSamplePos + 1) % samples.length;
        samples[latestSamplePos] = System.currentTimeMillis();
    }

    public int avg(long interval) {
        long time = System.currentTimeMillis();
        for (int i = 0; i < samples.length; ++i) {
            int pos = (latestSamplePos - i + samples.length) % samples.length;
            if (time - samples[pos] > interval) {
                return i;
            }
        }
        return samples.length;
    }

    public long limited(long... limits) {
        Preconditions.checkArgument(limits.length > 0);
        Preconditions.checkArgument(limits.length % 2 == 0);

        long time = System.currentTimeMillis();
        long maxNextInterval = 0L;

        for (int i = 0; i < limits.length; i += 2) {
            long interval = limits[i];
            long limit = limits[i + 1];

            int j = 0;

            while (j < samples.length) {
                int pos = (latestSamplePos - j + samples.length) % samples.length;
                long diff = time - samples[pos];

                if (diff >= interval) {
                    break;
                }

                if (j + 1 >= limit) {
                    long nextInterval = interval - diff;

                    if (nextInterval > maxNextInterval) {
                        maxNextInterval = nextInterval;
                        break;
                    }
                    break;
                } else {
                    ++j;
                }
            }
        }

        return maxNextInterval;
    }
}
