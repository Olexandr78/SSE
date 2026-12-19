package com.sasha.survival.entity;

import com.sasha.survival.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.fmllegacy.network.NetworkHooks;

public class VolgaEntity extends Entity {
    private double forwardSpeed;
    private float steering;
    private float throttle;
    private float brake;
    private float clutch = 1.0F;
    private int gear = 1;

    public VolgaEntity(EntityType<? extends VolgaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public VolgaEntity(Level level, double x, double y, double z) {
        this(ModEntities.VOLGA.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        forwardSpeed = tag.getDouble("ForwardSpeed");
        steering = tag.getFloat("Steering");
        gear = tag.getInt("Gear");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putDouble("ForwardSpeed", forwardSpeed);
        tag.putFloat("Steering", steering);
        tag.putInt("Gear", gear);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void applyDriverControls(float throttle, float brake, float steering, float clutch, int requestedGear) {
        this.throttle = clamp(throttle, 0.0F, 1.0F);
        this.brake = clamp(brake, 0.0F, 1.0F);
        this.steering = clamp(steering, -1.0F, 1.0F);
        this.clutch = clamp(clutch, 0.0F, 1.0F);
        if (this.clutch > 0.65F && requestedGear >= -1 && requestedGear <= 4) {
            this.gear = requestedGear;
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) return;

        if (!(getControllingPassenger() instanceof Player)) {
            throttle = 0.0F;
            brake = 0.0F;
            clutch = 1.0F;
            forwardSpeed *= 0.94D;
        } else {
            if (brake > 0.01F) {
                forwardSpeed *= Math.max(0.0D, 1.0D - brake * 0.22D);
            }

            // Four forward gears plus reverse. The clutch disconnects engine torque.
            if (clutch < 0.65F && brake < 0.05F) {
                double maxSpeed;
                double acceleration;
                switch (gear) {
                    case -1: maxSpeed = 0.14D; acceleration = 0.0030D; break;
                    case 1: maxSpeed = 0.18D; acceleration = 0.0048D; break;
                    case 2: maxSpeed = 0.29D; acceleration = 0.0038D; break;
                    case 3: maxSpeed = 0.43D; acceleration = 0.0030D; break;
                    case 4: maxSpeed = 0.60D; acceleration = 0.0024D; break;
                    default: maxSpeed = 0.0D; acceleration = 0.0D; break;
                }
                if (gear == -1) {
                    forwardSpeed = Math.max(-maxSpeed, forwardSpeed - acceleration * throttle);
                } else if (gear > 0) {
                    if (forwardSpeed < -0.01D) forwardSpeed *= 0.82D;
                    else forwardSpeed = Math.min(maxSpeed, forwardSpeed + acceleration * throttle);
                }
            } else {
                forwardSpeed *= 0.992D;
            }
        }

        double speedFactor = Math.min(1.0D, Math.abs(forwardSpeed) / 0.12D);
        setYRot(getYRot() - steering * (float)(1.8D * speedFactor * (forwardSpeed >= 0 ? 1 : -1)));
        yRotO = getYRot();

        double radians = Math.toRadians(getYRot());
        double dx = -Math.sin(radians) * forwardSpeed;
        double dz = Math.cos(radians) * forwardSpeed;

        if (!onGround) setDeltaMovement(dx, getDeltaMovement().y - 0.04D, dz);
        else setDeltaMovement(dx, 0.0D, dz);

        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().x * 0.985D, getDeltaMovement().y, getDeltaMovement().z * 0.985D);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && passenger instanceof Player;
    }

    @Override
    public double getPassengersRidingOffset() {
        return 0.78D;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return !isRemoved();
    }

    public int getGear() {
        return gear;
    }

    public double getSpeedBlocksPerTick() {
        return Math.abs(forwardSpeed);
    }
}
