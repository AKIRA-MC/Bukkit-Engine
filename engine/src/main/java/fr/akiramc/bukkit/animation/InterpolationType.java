package fr.akiramc.bukkit.animation;

public enum InterpolationType {
    LINEAR {
        @Override
        public double interpolate(double currentTime, double startTime, double endTime, double startValue, double endValue) {
            double t = (currentTime - startTime) / (endTime - startTime);
            return startValue + t * (endValue - startValue);
        }
    },
    EASE_IN {
        @Override
        public double interpolate(double currentTime, double startTime, double endTime, double startValue, double endValue) {
            double t = (currentTime - startTime) / (endTime - startTime);
            t = t * t;
            return startValue + t * (endValue - startValue);
        }
    },
    EASE_OUT {
        @Override
        public double interpolate(double currentTime, double startTime, double endTime, double startValue, double endValue) {
            double t = (currentTime - startTime) / (endTime - startTime);
            t = 1 - (1 - t) * (1 - t);
            return startValue + t * (endValue - startValue);
        }
    },
    EASE_IN_OUT {
        @Override
        public double interpolate(double currentTime, double startTime, double endTime, double startValue, double endValue) {
            double t = (currentTime - startTime) / (endTime - startTime);
            if (t < 0.5) {
                t = 2 * t * t;
            } else {
                t = -1 + (4 - 2 * t) * t;
            }
            return startValue + t * (endValue - startValue);
        }
    };

    public abstract double interpolate(double currentTime, double startTime, double endTime, double startValue, double endValue);
}

