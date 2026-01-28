package ltd.opens.mg.mc.core.blueprint;

import ltd.opens.mg.mc.core.blueprint.events.RegisterMGMCNodesEvent;
import ltd.opens.mg.mc.core.blueprint.nodes.*;

/**
 * 蓝图节点统一初始化入口
 */
public class NodeInitializer {
    /**
     * 初始化所有节点
     */
    public static void init() {
        RegisterMGMCNodesEvent event = new RegisterMGMCNodesEvent();

        // 直接调用所有内置节点类的注册方法
        MathNodes.onRegister(event);
        LogicNodes.onRegister(event);
        VariableNodes.onRegister(event);
        ConversionNodes.onRegister(event);
        ControlFlowNodes.onRegister(event);
        StringNodes.onRegister(event);
        ListNodes.onRegister(event);
        ActionNodes.onRegister(event);
        EventNodes.onRegister(event);
        GetEntityInfoNode.onRegister(event);
        SpecialNodes.onRegister(event);

        ltd.opens.mg.mc.MaingraphforMC.LOGGER.info("MGMC: All built-in nodes registered.");
        
        // 冻结注册表，防止运行时动态修改
        NodeRegistry.freeze();
    }
}
