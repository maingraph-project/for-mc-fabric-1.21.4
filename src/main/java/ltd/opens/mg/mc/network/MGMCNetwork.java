package ltd.opens.mg.mc.network;

import ltd.opens.mg.mc.network.payloads.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public class MGMCNetwork {

    public static void register() {
        // Register Payload Types
        // Client -> Server
        PayloadTypeRegistry.playC2S().register(RequestBlueprintListPayload.TYPE, RequestBlueprintListPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RequestBlueprintDataPayload.TYPE, RequestBlueprintDataPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(SaveBlueprintPayload.TYPE, SaveBlueprintPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(DeleteBlueprintPayload.TYPE, DeleteBlueprintPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RenameBlueprintPayload.TYPE, RenameBlueprintPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(DuplicateBlueprintPayload.TYPE, DuplicateBlueprintPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RequestMappingsPayload.TYPE, RequestMappingsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(SaveMappingsPayload.TYPE, SaveMappingsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(WorkbenchActionPayload.TYPE, WorkbenchActionPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(RequestExportPayload.TYPE, RequestExportPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(ImportBlueprintPayload.TYPE, ImportBlueprintPayload.STREAM_CODEC);

        // Server -> Client
        PayloadTypeRegistry.playS2C().register(ResponseBlueprintListPayload.TYPE, ResponseBlueprintListPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ResponseBlueprintDataPayload.TYPE, ResponseBlueprintDataPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SaveResultPayload.TYPE, SaveResultPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ResponseMappingsPayload.TYPE, ResponseMappingsPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(ResponseExportPayload.TYPE, ResponseExportPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(RuntimeErrorReportPayload.TYPE, RuntimeErrorReportPayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(OpenEditorPayload.TYPE, OpenEditorPayload.STREAM_CODEC);

        // Register Handlers
        // Client -> Server
        ServerPlayNetworking.registerGlobalReceiver(RequestBlueprintListPayload.TYPE, BlueprintNetworkHandler.Server::handleRequestList);
        ServerPlayNetworking.registerGlobalReceiver(RequestBlueprintDataPayload.TYPE, BlueprintNetworkHandler.Server::handleRequestData);
        ServerPlayNetworking.registerGlobalReceiver(SaveBlueprintPayload.TYPE, BlueprintNetworkHandler.Server::handleSave);
        ServerPlayNetworking.registerGlobalReceiver(DeleteBlueprintPayload.TYPE, BlueprintNetworkHandler.Server::handleDelete);
        ServerPlayNetworking.registerGlobalReceiver(RenameBlueprintPayload.TYPE, BlueprintNetworkHandler.Server::handleRename);
        ServerPlayNetworking.registerGlobalReceiver(DuplicateBlueprintPayload.TYPE, BlueprintNetworkHandler.Server::handleDuplicate);
        ServerPlayNetworking.registerGlobalReceiver(RequestMappingsPayload.TYPE, BlueprintNetworkHandler.Server::handleRequestMappings);
        ServerPlayNetworking.registerGlobalReceiver(SaveMappingsPayload.TYPE, BlueprintNetworkHandler.Server::handleSaveMappings);
        ServerPlayNetworking.registerGlobalReceiver(WorkbenchActionPayload.TYPE, BlueprintNetworkHandler.Server::handleWorkbenchAction);
        ServerPlayNetworking.registerGlobalReceiver(RequestExportPayload.TYPE, BlueprintNetworkHandler.Server::handleRequestExport);
        ServerPlayNetworking.registerGlobalReceiver(ImportBlueprintPayload.TYPE, BlueprintNetworkHandler.Server::handleImport);
    }

    public static void registerClient() {
        // Server -> Client Handlers
        ClientPlayNetworking.registerGlobalReceiver(ResponseBlueprintListPayload.TYPE, BlueprintNetworkHandler.Client::handleResponseList);
        ClientPlayNetworking.registerGlobalReceiver(ResponseBlueprintDataPayload.TYPE, BlueprintNetworkHandler.Client::handleResponseData);
        ClientPlayNetworking.registerGlobalReceiver(SaveResultPayload.TYPE, BlueprintNetworkHandler.Client::handleSaveResult);
        ClientPlayNetworking.registerGlobalReceiver(ResponseMappingsPayload.TYPE, BlueprintNetworkHandler.Client::handleResponseMappings);
        ClientPlayNetworking.registerGlobalReceiver(ResponseExportPayload.TYPE, BlueprintNetworkHandler.Client::handleResponseExport);
        ClientPlayNetworking.registerGlobalReceiver(RuntimeErrorReportPayload.TYPE, BlueprintNetworkHandler.Client::handleRuntimeError);
        ClientPlayNetworking.registerGlobalReceiver(OpenEditorPayload.TYPE, BlueprintNetworkHandler.Client::handleOpenEditor);
    }
}
