package com.sasha.survival.entity;

import com.sasha.survival.registry.ModEntities;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fmllegacy.network.NetworkHooks;

/**
 * Driveable GAZ-24-10. Speed is stored in blocks/tick; gear selection and
 * control input are authoritative on the server.
 */
public class VolgaEntity extends Entity {
    private static final EntityDataAccessor<Integer> DATA_GEAR =
        SynchedEntityData.defineId(VolgaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_STEERING =
        SynchedEntityData.defineId(VolgaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_SPEED =
        SynchedEntityData.defineId(VolgaEntity.class, EntityDataSerializers.FLOAT);

    private double forwardSpeed;
    private float steering;
    private float throttle;
    private float brake;
    private float clutch = 1.0F;
    private int lastControlTick = -1000;

    public VolgaEntity(EntityType<? extends VolgaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public VolgaEntity(Level level, double x, double y, double z) {
        this(ModEntities.VOLGA.get(), level);
        setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(DATA_GEAR, 1);
        entityData.define(DATA_STEERING, 0.0F);
        entityData.define(DATA_SPEED, 0.0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        forwardSpeed = tag.getDouble("ForwardSpeed");
        setGear(tag.contains("Gear") ? tag.getInt("Gear") : 1);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putDouble("ForwardSpeed", forwardSpeed);
        tag.putInt("Gear", getGear());
    }

    @Override
    public Packet<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    public void applyDriverControls(float throttle, float brake, float steering, float clutch, int requestedGear) {
        this.throttle = finiteClamp(throttle, 0.0F, 1.0F);
        this.brake = finiteClamp(brake, 0.0F, 1.0F);
        this.steering = finiteClamp(steering, -1.0F, 1.0F);
        this.entityData.set(DATA_STEERING, this.steering);
        this.clutch = finiteClamp(clutch, 0.0F, 1.0F);
        this.lastControlTick = tickCount;

        // The gearbox only accepts a shift while the clutch pedal is pressed.
        if (this.clutch > 0.65F && requestedGear >= -1 && requestedGear <= 4) {
            setGear(requestedGear);
        }
    }

    private static float finiteClamp(float value, float min, float max) {
        if (Float.isNaN(value) || Float.isInfinite(value)) return 0.0F;
        return Math.max(min, Math.min(max, value));
    }

    private void setGear(int value) {
        entityData.set(DATA_GEAR, Math.max(-1, Math.min(4, value)));
    }

    public int getGear() {
        return entityData.get(DATA_GEAR);
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) return;

        boolean hasDriver = getControllingPassenger() instanceof Player;
        // If packets stop arriving (pause, lag or a lost connection), release
        // the accelerator instead of leaving the car permanently powered.
        if (!hasDriver || tickCount - lastControlTick > 8) {
            throttle = 0.0F;
            brake = hasDriver ? 0.35F : 0.0F;
            steering = 0.0F;
            clutch = 1.0F;
        }
        // Keep front-wheel steering animated on clients even after input times out.
        entityData.set(DATA_STEERING, steering);

        if (!hasDriver) {
            forwardSpeed *= 0.94D;
        } else {
            if (brake > 0.01F) {
                forwardSpeed *= Math.max(0.0D, 1.0D - brake * 0.24D);
            }

            if (clutch < 0.65F && brake < 0.05F) {
                double maxSpeed;
                double acceleration;
                switch (getGear()) {
                    case -1: maxSpeed = 0.24D; acceleration = 0.0060D; break;
                    case 1: maxSpeed = 0.42D; acceleration = 0.0140D; break;
                    case 2: maxSpeed = 0.78D; acceleration = 0.0100D; break;
                    case 3: maxSpeed = 1.30D; acceleration = 0.0070D; break;
                    case 4: maxSpeed = 1.85D; acceleration = 0.0048D; break;
                    default: maxSpeed = 0.0D; acceleration = 0.0D; break;
                }

                if (getGear() == -1) {
                    if (forwardSpeed > 0.01D) forwardSpeed *= 0.82D;
                    else forwardSpeed = Math.max(-maxSpeed, forwardSpeed - acceleration * throttle);
                } else if (getGear() > 0) {
                    if (forwardSpeed < -0.01D) forwardSpeed *= 0.82D;
                    else forwardSpeed = Math.min(maxSpeed, forwardSpeed + acceleration * throttle);
                } else {
                    forwardSpeed *= 0.94D;
                }
            } else {
                // Disengaged clutch: the car coasts instead of receiving engine torque.
                forwardSpeed *= 0.994D;
            }
        }

        // Steering authority grows with speed, but the car can still turn slowly in a yard.
        double speedFactor = Math.min(1.0D, Math.abs(forwardSpeed) / 0.20D);
        float yawChange = steering * (float)(1.55D * (0.18D + 0.82D * speedFactor));
        if (forwardSpeed < -0.01D) yawChange = -yawChange;
        setYRot(getYRot() - yawChange);
        yRotO = getYRot();

        double radians = Math.toRadians(getYRot());
        double dx = -Math.sin(radians) * forwardSpeed;
        double dz = Math.cos(radians) * forwardSpeed;

        if (!onGround) {
            setDeltaMovement(dx, Math.max(-0.45D, getDeltaMovement().y - 0.04D), dz);
        } else {
            setDeltaMovement(dx, 0.0D, dz);
        }

        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) forwardSpeed *= 0.45D;
        if (verticalCollision) setDeltaMovement(getDeltaMovement().x, 0.0D, getDeltaMovement().z);

        double drag = onGround ? 0.985D : 0.995D;
        setDeltaMovement(getDeltaMovement().x * drag, getDeltaMovement().y, getDeltaMovement().z * drag);
        if (Math.abs(forwardSpeed) < 0.001D) forwardSpeed = 0.0D;
        entityData.set(DATA_SPEED, (float)forwardSpeed);
    }

    /**
     * The car is almost twice as long as it is wide. EntityDimensions only
     * provides a square horizontal footprint, so use a yaw-aware AABB.
     */
    @Override
    protected AABB makeBoundingBox() {
        double halfWidth = 1.075D;
        double halfLength = 1.95D;
        double yaw = Math.toRadians(getYRot());
        double halfX = Math.abs(Math.cos(yaw)) * halfWidth + Math.abs(Math.sin(yaw)) * halfLength;
        double halfZ = Math.abs(Math.sin(yaw)) * halfWidth + Math.abs(Math.cos(yaw)) * halfLength;
        return new AABB(getX() - halfX, getY(), getZ() - halfZ,
            getX() + halfX, getY() + getBbHeight(), getZ() + halfZ);
    }

    /**
     * This is a plain Entity rather than a Boat/Mob, so explicitly expose the
     * seated player as the driver. Without this override the server treated
     * the car as driverless and discarded all incoming keyboard/wheel input.
     */
    @Override
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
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

    public double getSpeedBlocksPerTick() {
        return Math.abs(forwardSpeed);
    }

    /** Signed server-synchronised speed for client-side wheel animation. */
    public float getRenderSpeed() {
        return entityData.get(DATA_SPEED);
    }

    /** Server-synchronised steering angle for the front wheels. */
    public float getRenderSteering() {
        return entityData.get(DATA_STEERING);
    }
}
