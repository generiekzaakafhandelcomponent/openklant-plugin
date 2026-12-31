export interface GetOrCreateActorConfig {
    naam: string;
    soortActor: string;
    objectId: string;
    codeObjecttype: string;
    codeRegister: string;
    codeSoortObjectId: string;
    functie?: string;
    emailadres?: string;
    telefoonnummer?: string;
    omschrijving?: string;
    faxnummer?: string;
    resultPvName: string;
    createdPvName?: string;
}
