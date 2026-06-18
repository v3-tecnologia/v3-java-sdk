# Adding New Commands

This guide shows how to add new typed commands to the V3 Java SDK.

## Quick Template

Every command should follow this pattern:

```java
package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * [Description of what the command does]
 */
public class YourNewCommand implements Command {
    @JsonProperty("type")
    private final String type = "YOUR_COMMAND_TYPE";
    
    // Your command-specific fields
    private String field1;
    private Integer field2;

    public YourNewCommand() {
    }

    private YourNewCommand(Builder builder) {
        this.field1 = builder.field1;
        this.field2 = builder.field2;
    }

    @Override
    public String getType() {
        return type;
    }

    public String getField1() {
        return field1;
    }

    public Integer getField2() {
        return field2;
    }

    /**
     * Fluent builder for ergonomic construction
     */
    public static class Builder {
        private String field1;
        private Integer field2;

        public Builder field1(String field1) {
            this.field1 = field1;
            return this;
        }

        public Builder field2(Integer field2) {
            this.field2 = field2;
            return this;
        }

        public YourNewCommand build() {
            return new YourNewCommand(this);
        }
    }

    @Override
    public String toString() {
        return "YourNewCommand{" +
                "type='" + type + '\'' +
                ", field1='" + field1 + '\'' +
                ", field2=" + field2 +
                '}';
    }
}
```

## Real Example: DeleteWifiCommand

Let's walk through adding a command to delete WiFi:

### 1. Create the Command Class

```java
package br.com.v3.sdk.api.orders.commands;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Delete WiFi network command
 */
public class DeleteWifiCommand implements Command {
    @JsonProperty("type")
    private final String type = "DELETE_WIFI";

    @JsonProperty("parameters")
    private Parameter[] parameters;

    public DeleteWifiCommand() {
    }

    private DeleteWifiCommand(Builder builder) {
        this.parameters = builder.parameters != null ? new Parameter[]{builder.parameters} : null;
    }

    public String getType() {
        return type;
    }

    public Parameter[] getParameters() {
        return parameters;
    }

    public static class Parameter {
        @JsonProperty("ssid")
        private String ssid;

        public Parameter() {
        }

        public Parameter(String ssid) {
            this.ssid = ssid;
        }

        public String getSsid() {
            return ssid;
        }

        @Override
        public String toString() {
            return "Parameter{" +
                    "ssid='" + ssid + '\'' +
                    '}';
        }
    }

    public static class Builder {
        private Parameter parameters;

        public Builder ssid(String ssid) {
            if (parameters == null) {
                parameters = new Parameter();
            }
            parameters.ssid = ssid;
            return this;
        }

        public DeleteWifiCommand build() {
            return new DeleteWifiCommand(this);
        }
    }

    @Override
    public String toString() {
        return "DeleteWifiCommand{" +
                "type='" + type + '\'' +
                '}';
    }
}
```

### 2. Use It in Code

```java
var deleteWifi = new DeleteWifiCommand.Builder()
    .ssid("OldNetwork")
    .build();

var order = new Order.Builder()
    .command(deleteWifi)
    .build();

Device device = Device.of(client, "device-001");
device.orders().apply(order);
```

## Pattern Guidelines

### Command Type Names

- Must be UPPERCASE with underscores: `DELETE_WIFI`, `CONFIG_AUDIO`, `REQUEST_IMAGE`
- Should match the JSON API specification
- Matches the class name but in UPPERCASE with underscores

### Parameters

If your command has parameters:

1. **Create a nested `Parameter` class**
   ```java
   public static class Parameter {
       private String field1;
       private Integer field2;
       
       // Constructor, getters, toString
   }
   ```

2. **Store as array in command**
   ```java
   @JsonProperty("parameters")
   private Parameter[] parameters;
   ```

3. **Create builder method for Parameter**
   ```java
   public Builder field1(String value) {
       if (parameters == null) {
           parameters = new Parameter();
       }
       parameters.field1 = value;
       return this;
   }
   ```

If no parameters needed:
```java
public class SimpleCommand implements Command {
    private final String type = "SIMPLE";
    
    // No parameters!
    
    @Override
    public String getType() {
        return type;
    }
}
```

### Jackson Annotations

Always use `@JsonProperty` for JSON serialization mapping:
```java
@JsonProperty("type")
private final String type = "YOUR_TYPE";

@JsonProperty("parameters")
private Parameter[] parameters;
```

## Testing Your Command

```java
@Test
public void testDeleteWifiCommandBuilder() {
    var cmd = new DeleteWifiCommand.Builder()
        .ssid("TestNetwork")
        .build();
    
    assertEquals("DELETE_WIFI", cmd.getType());
    assertNotNull(cmd.getParameters());
    assertEquals("TestNetwork", cmd.getParameters()[0].getSsid());
}

@Test
public void testCommandSerialization() throws IOException {
    var cmd = new DeleteWifiCommand.Builder().ssid("MyNet").build();
    
    ObjectMapper mapper = new ObjectMapper();
    String json = mapper.writeValueAsString(cmd);
    
    assertTrue(json.contains("\"type\":\"DELETE_WIFI\""));
    assertTrue(json.contains("\"ssid\":\"MyNet\""));
}

@Test
public void testOrderWithCommand() {
    var cmd = new DeleteWifiCommand.Builder().ssid("Net").build();
    var order = new Order.Builder()
        .command(cmd)
        .build();

    assertEquals(cmd, order.getCommand());
    assertEquals("DELETE_WIFI", order.getCommand().getType());
}
```

## File Locations

- **New command files**: Place in `api-orders/src/main/java/br/com/v3/sdk/api/orders/commands/`
- **Tests**: Place in `api-orders/src/test/java/br/com/v3/sdk/api/orders/commands/`
- **Documentation**: Update [GUIDE.md](../docs/GUIDE.md) with usage examples

## Available Commands

Current commands in the SDK:

| Command | Class | Use Case |
|---------|-------|----------|
| REBOOT | `RebootCommand` | Device restart with optional delay |
| CONFIG_AUDIO | `ConfigAudioCommand` | Audio settings (volume, enabled) |
| ADD_WIFI | `AddWifiCommand` | Add WiFi network (SSID, password) |
| REQUEST_IMAGE | `RequestImageCommand` | Capture device image |
| REQUEST_VIDEO | `RequestVideoCommand` | Stream device video |

Planned commands:

- DELETE_WIFI - Remove WiFi network
- CONFIG_PERIODIC - Periodic task configuration
- CONFIG_VISION - Vision/camera settings
- DEVICE_STATE - Query device state

## Integration with Order Builder

Once created, your command integrates seamlessly with the Order builder:

```java
// Works for any command type!
var order = new Order.Builder()
    .command(new YourNewCommand.Builder()...build())
    .build();

Device device = Device.of(client, "dev-001");
device.orders().apply(order);
```

## Backwards Compatibility

Commands do NOT affect backwards compatibility since:
1. They're new additions
2. Existing Order instances can use any Command implementation
3. The generic ClientApi remains stable

## Questions?

See the existing command implementations:
- [RebootCommand.java](../../api-orders/src/main/java/br/com/v3/sdk/api/orders/commands/RebootCommand.java)
- [ConfigAudioCommand.java](../../api-orders/src/main/java/br/com/v3/sdk/api/orders/commands/ConfigAudioCommand.java)
- [AddWifiCommand.java](../../api-orders/src/main/java/br/com/v3/sdk/api/orders/commands/AddWifiCommand.java)

Use the public entity API for command execution in consumers:

```java
Device device = Device.of(client, "device-001");
device.orders().apply(order);
```

---

Last updated: 2026-06-17
