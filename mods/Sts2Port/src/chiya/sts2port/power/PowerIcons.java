package chiya.sts2port.power;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;

import java.util.HashMap;

/** 自定义能力图标加载工具（带缓存）。 */
public final class PowerIcons {
    private static final HashMap<String, TextureAtlas.AtlasRegion> CACHE = new HashMap<String, TextureAtlas.AtlasRegion>();

    private PowerIcons() {
    }

    public static TextureAtlas.AtlasRegion load(String path) {
        TextureAtlas.AtlasRegion cached = CACHE.get(path);
        if (cached != null) {
            return cached;
        }
        Texture tex = new Texture(path);
        TextureAtlas.AtlasRegion region = new TextureAtlas.AtlasRegion(tex, 0, 0, tex.getWidth(), tex.getHeight());
        CACHE.put(path, region);
        return region;
    }
}
