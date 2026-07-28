package dev.mrmulle.rollingtones.config;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TuningData {
    public int format = 1;
    public Map<String, SurfaceTuning> surfaces = new LinkedHashMap<>();
    public Map<String, BlockTuning> blocks = new LinkedHashMap<>();
    public Map<String, BlockTuning> tags = new LinkedHashMap<>();
    public Map<String, WheelTuning> wheels = new LinkedHashMap<>();

    public static class ChannelTuning {
        public Double volume;
        public Double pitch;
    }

    public static final class SurfaceTuning {
        public ChannelTuning rolling;
        public ChannelTuning skidding;
    }

    public static final class BlockTuning {
        public String surface;
        public ChannelTuning rolling;
        public ChannelTuning skidding;
    }

    public static final class WheelTuning {
        public Double rollingVolume;
        public Double rollingPitch;
        public Double skiddingVolume;
        public Double skiddingPitch;
    }
}
