package mcp.mobius.waila.overlay;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizons.wdmla.overlay.RayTracing;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mcp.mobius.waila.api.BackwardCompatibility;
import mcp.mobius.waila.api.IWailaBlockDecorator;
import mcp.mobius.waila.api.impl.ConfigHandler;
import mcp.mobius.waila.api.impl.DataAccessorCommon;
import mcp.mobius.waila.api.impl.ModuleRegistrar;
import mcp.mobius.waila.utils.WailaExceptionHandler;

/**
 * Renders decorator in world.
 * 
 * @see IWailaBlockDecorator
 */
@Deprecated
@BackwardCompatibility
public class DecoratorRenderer {

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        MovingObjectPosition target = RayTracing.instance().getTarget();
        if (target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        double partialTicks = event.partialTicks;

        DataAccessorCommon accessor = DataAccessorCommon.instance;
        World world = Minecraft.getMinecraft().theWorld;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        EntityLivingBase viewEntity = Minecraft.getMinecraft().renderViewEntity;

        if (world == null || player == null || viewEntity == null) return;

        Block block = world.getBlock(target.blockX, target.blockY, target.blockZ);
        if (!ModuleRegistrar.instance().hasBlockDecorator(block)) return;

        accessor.set(world, player, target, viewEntity, partialTicks);

        ItemStack targetStack = RayTracing.instance().getTargetStack();
        if (targetStack == null) return;

        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        for (List<IWailaBlockDecorator> decoratorsList : ModuleRegistrar.instance().getBlockDecorators(block)
                .values()) {
            for (IWailaBlockDecorator decorator : decoratorsList) try {
                GL11.glPushMatrix();
                decorator.decorateBlock(targetStack, accessor, ConfigHandler.instance());
                GL11.glPopMatrix();
            } catch (Throwable e) {
                GL11.glPopMatrix();
                WailaExceptionHandler.handleErr(e, decorator.getClass().toString(), null);
            }
        }

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glPopAttrib();

    }
}
