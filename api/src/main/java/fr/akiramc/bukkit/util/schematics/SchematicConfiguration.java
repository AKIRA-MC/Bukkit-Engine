package fr.akiramc.bukkit.util.schematics;

/**
 * Configuration for schematic operations using Builder pattern
 */
public class SchematicConfiguration {
    
    private final boolean async;
    private final boolean useOffset;
    private final boolean unloadChunks;
    private final int chunksPerTick;
    private final long logInterval;
    
    private SchematicConfiguration(Builder builder) {
        this.async = builder.async;
        this.useOffset = builder.useOffset;
        this.unloadChunks = builder.unloadChunks;
        this.chunksPerTick = builder.chunksPerTick;
        this.logInterval = builder.logInterval;
    }
    
    // Getters
    public boolean isAsync() {
        return async;
    }
    
    public boolean isUseOffset() {
        return useOffset;
    }
    
    public boolean isUnloadChunks() {
        return unloadChunks;
    }
    
    public int getChunksPerTick() {
        return chunksPerTick;
    }
    
    public long getLogInterval() {
        return logInterval;
    }
    
    // Builder
    public static Builder builder() {
        return new Builder();
    }
    
    public static class Builder {
        private boolean async = true;
        private boolean useOffset = false;
        private boolean unloadChunks = false;
        private int chunksPerTick = 5;
        private long logInterval = 10000; // 10 seconds
        
        public Builder async(boolean async) {
            this.async = async;
            return this;
        }
        
        public Builder useOffset(boolean useOffset) {
            this.useOffset = useOffset;
            return this;
        }
        
        public Builder unloadChunks(boolean unloadChunks) {
            this.unloadChunks = unloadChunks;
            return this;
        }
        
        public Builder chunksPerTick(int chunksPerTick) {
            this.chunksPerTick = chunksPerTick;
            return this;
        }
        
        public Builder logInterval(long logInterval) {
            this.logInterval = logInterval;
            return this;
        }
        
        public SchematicConfiguration build() {
            return new SchematicConfiguration(this);
        }
    }
}