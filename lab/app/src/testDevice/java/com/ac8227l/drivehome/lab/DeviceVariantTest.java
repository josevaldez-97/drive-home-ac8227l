package com.ac8227l.drivehome.lab;
import com.ac8227l.drivehome.lab.media.AndroidSessionBackend;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=27)
public class DeviceVariantTest {
    @Test public void productionVariantHasNoSimulationEndpoints(){assertFalse(BuildConfig.SIMULATION);LabEnvironment env=EnvironmentFactory.create(RuntimeEnvironment.getApplication());assertTrue(env.media() instanceof AndroidSessionBackend);assertEquals(0,env.scenarios().length);assertFalse(env.radio().available());try{Class.forName("com.ac8227l.drivehome.lab.simulation.SimulatedMediaBackend");fail("Simulation class in device build");}catch(ClassNotFoundException expected){}}
}
