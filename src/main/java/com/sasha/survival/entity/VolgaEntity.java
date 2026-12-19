package com.sasha.survival.entity;

import com.sasha.survival.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkHooks;

public class VolgaEntity extends Entity {
    private static final double MAX_FORWARD_SPEED = 0.62D;
    private static final double MAX_REVERSE_SPEED = 0.20D;
    private static final double ACCELERATION = 0.012D;
    private static final double FRICTION = 0.985D;
    private static final double BRAKE = 0.90D;
    private double forwardSpeed;
    private float steering;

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
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putDouble("ForwardSpeed", forwardSpeed);
        tag.putFloat("Steering", steering);
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) return;

        Entity rider = getControllingPassenger();
        if (rider instanceof Player) {
            Player driver = (Player) rider;
            float throttle = driver.zza;
            float turn = driver.xxa;

            if (throttle > 0.01F) {
                forwardSpeed = Math.min(MAX_FORWARD_SPEED, forwardSpeed + ACCELERATION * throttle);
            } else if (throttle < -0.01F) {
                if (forwardSpeed > 0.015D) {
                    forwardSpeed *= BRAKE;
                } else {
                    forwardSpeed = Math.max(-MAX_REVERSE_SPEED, forwardSpeed + ACCELERATION * throttle * 0.55D);
                }
            } else {
                forwardSpeed *= FRICTION;
            }

            steering = turn;
            double speedFactor = Math.min(1.0D, Math.abs(forwardSpeed) / 0.12D);
            setYRot(getYRot() - steering * (float)(2.1D * speedFactor * (forwardSpeed >= 0 ? 1 : -1)));
            yRotO = getYRot();

            double radians = Math.toRadians(getYRot());
            double dx = -Math.sin(radians) * forwardSpeed;
            double dz = Math.cos(radians) * forwardSpeed;
            setDeltaMovement(dx, getDeltaMovement().y, dz);
        } else {
            forwardSpeed *= 0.94D;
            setDeltaMovement(getDeltaMovement().x * 0.94D, getDeltaMovement().y, getDeltaMovement().z * 0.94D);
        }

        if (!onGround) setDeltaMovement(getDeltaMovement().x, getDeltaMovement().y - 0.04D, getDeltaMovement().z);
        else setDeltaMovement(getDeltaMovement().x, 0.0D, getDeltaMovement().z);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(getDeltaMovement().x * 0.80D, getDeltaMovement().y, getDeltaMovement().z * 0.80D);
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
}
