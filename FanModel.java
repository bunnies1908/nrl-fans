package com.nrlfans.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Humanoid model whose arms wave/punch the air depending on the crowd mood. */
public class FanModel extends HumanoidModel<FanRenderState> {
	public FanModel(ModelPart root) { super(root); }

	@Override public void setupAnim(FanRenderState s) {
		super.setupAnim(s);
		float t = s.ageInTicks;
		switch (s.anim) {
			case 1 -> { // cheer: both arms pumping
				this.rightArm.xRot = -2.6f + Mth.sin(t * 0.8f) * 0.35f;
				this.leftArm.xRot  = -2.6f - Mth.sin(t * 0.8f) * 0.35f;
			}
			case 2 -> { // wave: right arm (holding the flag) swings side to side, overhead
				this.rightArm.xRot = -2.9f;
				this.rightArm.zRot = Mth.sin(t * 0.5f) * 0.6f;
				this.leftArm.xRot  = -2.4f;
			}
			case 3 -> { // sing: arms up, swaying
				this.rightArm.xRot = -2.5f; this.leftArm.xRot = -2.5f;
				this.rightArm.zRot = 0.3f + Mth.sin(t * 0.25f) * 0.25f;
				this.leftArm.zRot  = -0.3f - Mth.sin(t * 0.25f) * 0.25f;
			}
			default -> {}
		}
	}
}
