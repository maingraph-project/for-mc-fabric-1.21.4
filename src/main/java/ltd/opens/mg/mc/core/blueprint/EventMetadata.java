package ltd.opens.mg.mc.core.blueprint;

import ltd.opens.mg.mc.core.blueprint.engine.NodeContext;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 存储事件节点的监听元数据
 */
public record EventMetadata(
    Class<?> eventClass,
    BiConsumer<Object, NodeContext.Builder> contextPopulator,
    Function<Object, String> routingIdExtractor,
    EventContextProvider<Object> contextProvider
) {
    // 兼容旧构造函数
    @SuppressWarnings("unchecked")
    public EventMetadata(Class<?> eventClass, 
                         BiConsumer<Object, NodeContext.Builder> contextPopulator, 
                         Function<Object, String> routingIdExtractor) {
        this(eventClass, contextPopulator, routingIdExtractor, (EventContextProvider<Object>) ContextProviders.getProvider(eventClass));
    }
}
