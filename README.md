# TDMC Service Broker

A proof-of-concept implementation of an Open Service Broker API compatible service broker for Tanzu Data Management Console (TDMC). This project demonstrates how TDMC services could be integrated with Cloud Foundry, Kubernetes, and other platforms that support the Open Service Broker specification.

> **⚠️ Important Notice**: This is a simple proof of concept demonstration of how a TDMC broker might work. It is **not a supported product** from Broadcom and should not be used in production environments.

## Overview

The TDMC Service Broker implements the [Open Service Broker API](https://www.openservicebrokerapi.org/) specification to enable provisioning and management of TDMC-managed data services (such as PostgreSQL, MySQL, etc.) through standard service broker interfaces.

### Key Features

- **Service Catalog Integration**: Dynamically fetches available TDMC services and instance types to build the service broker catalog
- **Asynchronous Operations**: Supports async service instance creation and deletion with proper status polling
- **Authentication**: Automatic JWT token management with TDMC's custom authentication system
- **SSL Support**: Configurable SSL certificate trust for TDMC API endpoints
- **Reactive Implementation**: Built using Spring WebFlux for non-blocking, reactive operations

### Architecture

The broker is built using Spring Boot and consists of several key components:

- **TdmcCatalogService**: Implements the Open Service Broker catalog endpoints, fetching service definitions from TDMC
- **TdmcServiceInstanceService**: Handles service instance lifecycle operations (create, delete, get status)
- **TdmcControllerClient**: HTTP client for TDMC Controller API (service and cluster management)
- **TdmcTaskClient**: HTTP client for TDMC Task API (operation status tracking)
- **TdmcAuthClient**: HTTP client for TDMC Authentication API
- **TdmcAuthenticationInterceptor**: Automatic JWT token management and request authentication

## Prerequisites

Before using this broker, you need to set up a service account in TDMC with appropriate permissions.

### 1. Create Service Account in TDMC

1. **Log into TDMC UI** and ensure you are in the organization you want to attach to the broker
2. Navigate to **Identity & Access Management** → **Identities**
3. Select the **Service Accounts** tab
4. Click **Add New Service Account** and create the service account
5. Note down the following values after creation:
   - **Client ID** (e.g., `176ce9d3-03dd-43c0-81f4-6ac0fa77243e-us-cf-broker`)
   - **Client Secret** (e.g., `zRRGSNSn89lR3wtO••••••••••••••••`)
   - **Organization ID** (e.g., `176ce9d3-03dd-43c0-81f4-6ac0fa77243e`)

### 2. Configure Service Account Permissions

The service account needs to be granted the `StgManagedDataService:SRE` role to manage data services. Use the following process:

#### Step 1: Get Authentication Token

First, obtain a JWT token using your TDMC user credentials and store it in an environment variable:

```bash
export TDMC_TOKEN=$(http POST https://tdmc-cp-lab-01.tdmc.tanzu.lab/api/authservice/auth/login \
  --verify=false \
  --headers \
  username='<your-sre-username>' \
  password='<your-password>' 2>&1 | \
  grep -i '^Set-Cookie: csp-auth-token' | \
  awk -F'csp-auth-token=' '{print $2}' | \
  awk -F';' '{print $1}')
```

Replace `<your-sre-username>` and `<your-password>` with your actual TDMC credentials.

#### Step 2: Grant Service Account Permissions

Use the token environment variable to grant the service account the required permissions:

```bash
http PATCH https://tdmc-cp-lab-01.tdmc.tanzu.lab/api/authservice/oauthapps/<client-id> \
  Content-Type:application/json \
  csp-auth-token:$TDMC_TOKEN \
  serviceScopes:='[{"roles":[{"name":"StgManagedDataService:SRE"}]}]'
```

Replace `<client-id>` with the Client ID from your service account.

## Configuration

### Environment Variables

The broker uses environment variables for configuration. Create a `.envrc` file (if using direnv) or set these environment variables:

```bash
# TDMC Authentication Configuration
export TDMC_AUTH_CLIENT_ID="your-client-id-here"
export TDMC_AUTH_CLIENT_SECRET="your-client-secret-here"
export TDMC_AUTH_ORG_ID="your-org-id-here"

# TDMC API Configuration
export TDMC_API_BASE="https://your-tdmc-instance.com/api"
```

### SSL Configuration

The broker includes SSL certificate configuration in `application.yaml`. Update the certificate section with your TDMC instance's certificate if using custom/self-signed certificates.

## Building and Running

### Prerequisites

- Java 17 or later
- Maven 3.6 or later

### Build

```bash
mvn clean package
```

### Run

```bash
# If using direnv
direnv allow
java -jar target/tdmc-broker-*.jar

# Or set environment variables manually
TDMC_AUTH_CLIENT_ID="..." TDMC_AUTH_CLIENT_SECRET="..." java -jar target/tdmc-broker-*.jar
```

The broker will start on port 8080 by default.

## API Endpoints

The broker implements the standard Open Service Broker API endpoints:

- `GET /v2/catalog` - Get service catalog
- `PUT /v2/service_instances/{instance_id}` - Create service instance
- `DELETE /v2/service_instances/{instance_id}` - Delete service instance
- `GET /v2/service_instances/{instance_id}/last_operation` - Get operation status

## Testing

### Unit Tests

Run the test suite:

```bash
mvn test
```

### Manual Testing

Test the catalog endpoint:

```bash
curl http://localhost:8080/v2/catalog
```

### Cloud Foundry Integration Testing

To test the broker with Cloud Foundry, you'll need to register it as a service broker. One easy way to make the broker accessible is to deploy it as a Cloud Foundry application.

#### Prerequisites

- CF CLI installed and logged into your Cloud Foundry instance
- Admin privileges in your CF org/space for service broker registration
- Java buildpack available in your CF instance

#### Deploy Broker to Cloud Foundry (Optional)

If you want to easily host the broker in Cloud Foundry:

1. **Update the manifest file** (`manifest.yml`) with your TDMC credentials:

```yaml
# Edit the env variables in manifest.yml:
env:
  TDMC_AUTH_CLIENT_ID: "your-actual-client-id"
  TDMC_AUTH_CLIENT_SECRET: "your-actual-client-secret"
  TDMC_AUTH_ORG_ID: "your-actual-org-id"
  TDMC_API_BASE: "https://tdmc-cp-lab-01.tdmc.tanzu.lab/api"
```

2. **Build the application**:

```bash
mvn clean package
```

3. **Push the application to Cloud Foundry**:

```bash
cf push
```

4. **Verify the application is running**:

```bash
cf apps
cf logs tdmc-broker --recent
```

5. **Test the broker endpoints**:

```bash
# Get the application URL
cf app tdmc-broker

# Test the catalog endpoint
curl https://tdmc-broker.<your-cf-domain>/v2/catalog
```

#### Register the Service Broker

1. **Register the broker** (replace `<broker-url>` with your broker's accessible URL):

```bash
cf create-service-broker tdmc-broker admin password <broker-url>
```

> **Note**: This example uses basic auth with `admin/password`. In production, implement proper authentication.

2. **Enable service access** for your organization:

```bash
# List available service offerings
cf service-access

# Enable access to TDMC service offerings for your org
cf enable-service-access MYSQL -o <your-org> -b tdmc-broker
cf enable-service-access POSTGRES -o <your-org> -b tdmc-broker
cf enable-service-access RABBITMQ -o <your-org> -b tdmc-broker
cf enable-service-access VALKEY -o <your-org> -b tdmc-broker


# Or enable for all orgs (if you have admin privileges)
cf enable-service-access MYSQL -b tdmc-broker
cf enable-service-access POSTGRES -b tdmc-broker
cf enable-service-access RABBITMQ -b tdmc-broker
cf enable-service-access VALKEY -b tdmc-broker
```

3. **View the service catalog**:

```bash
cf marketplace
```

You should see the TDMC services listed in the marketplace.

#### Test Service Operations

1. **Create a service instance**:

```bash
cf create-service <service-name> <plan-name> my-postgres-instance
```

2. **Check service instance status**:

```bash
cf service my-postgres-instance
```

3. **Delete the service instance** (when done testing):

```bash
cf delete-service my-postgres-instance
```

#### Unregister the Service Broker

When finished testing:

```bash
# First, delete any service instances
cf delete-service my-postgres-instance

# Then unregister the broker
cf delete-service-broker tdmc-broker
```

## Limitations

This proof-of-concept implementation has several limitations:

- **No binding support**: Service binding operations are not implemented
- **Limited error handling**: Basic error handling for demonstration purposes
- **No persistent storage**: Service instance mappings are stored in memory
- **Basic authentication**: Uses simple JWT token caching without advanced retry logic
- **Limited configuration**: Hardcoded defaults for many TDMC parameters

## Development

### Project Structure

```
src/main/java/com/broadcom/tanzu/se/tdmcbroker/
├── TdmcBrokerApplication.java           # Main Spring Boot application
├── TdmcCatalogService.java              # Service broker catalog implementation
├── TdmcServiceInstanceService.java      # Service instance lifecycle management
├── TdmcWebClientConfig.java             # WebClient and HTTP client configuration
├── TdmcAuthenticationInterceptor.java   # JWT token management
├── ServiceInstanceRepository.java       # In-memory service instance storage
├── TdmcControllerClient.java            # TDMC Controller API client
├── TdmcTaskClient.java                  # TDMC Task API client
├── TdmcAuthClient.java                  # TDMC Auth API client
└── model/                               # Data transfer objects
    ├── TokenExchangeDto.java
    ├── MdsCreateClusterDTO.java
    ├── MdsTaskDto.java
    └── ... (other DTOs)
```

### Key Technologies

- **Spring Boot 3.x**: Main application framework
- **Spring WebFlux**: Reactive web framework
- **Spring Cloud Service Broker**: Open Service Broker API implementation
- **Spring WebClient**: HTTP client with authentication interceptors
- **Jackson**: JSON serialization/deserialization

## Contributing

This is a proof-of-concept project for demonstration purposes. If you find issues or have suggestions, please feel free to open issues or submit pull requests.

## License

This project is provided as-is for demonstration purposes. Please refer to your Broadcom licensing agreements for any production use considerations.