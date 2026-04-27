package br.gov.ba.alba.service;



import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.gov.ba.alba.dto.ItemsCargo;
import br.gov.ba.alba.dto.NopaperCargoDTO;
import br.gov.ba.alba.dto.NopaperResquestPost;
import br.gov.ba.alba.dto.NopaperUserGroupDTO;
import br.gov.ba.alba.dto.NopaperUsuarioDTO;
import br.gov.ba.alba.dto.NopaperUsuarioInsertDTO;
import br.gov.ba.alba.dto.NopaperUsuarioUpdateDTO;
import br.gov.ba.alba.dto.UserAccountGroups;

@Service
public class NopaperParserService {	
	
	public NopaperResquestPost nopaperParserCargo(NopaperCargoDTO  nopaperCargoDTO ) {
		
		NopaperResquestPost nopaperRequest = new NopaperResquestPost();
		
		List<ItemsCargo> items = new ArrayList<>();
		
		ItemsCargo item = new ItemsCargo();
		
		item.setCreatedAt(LocalDateTime.now().toString());
		item.setDescription(nopaperCargoDTO.getDescription());
//		item.setExternalId(nopaperCargoDTO.getExternalId());
		item.setName(nopaperCargoDTO.getName());
//		item.setOrder(nopaperCargoDTO.getOrder());
		item.setTypeId(nopaperCargoDTO.getTypeId());
		item.setTypeName(nopaperCargoDTO.getTypeName());
		items.add(item);
		
		nopaperRequest.setItems(items);		
		
		return nopaperRequest;		
	}	
	
	public ItemsCargo nopaperParserItemsCargo(NopaperCargoDTO  nopaperCargoDTO ) {		
	
		ItemsCargo item = new ItemsCargo();
		
		item.setCreatedAt(LocalDateTime.now().toString());
		item.setDescription(nopaperCargoDTO.getDescription());
//		item.setExternalId(nopaperCargoDTO.getExternalId());
		item.setName(nopaperCargoDTO.getName());
//		item.setOrder(nopaperCargoDTO.getOrder());
		item.setTypeId(nopaperCargoDTO.getTypeId());
		item.setTypeName(nopaperCargoDTO.getTypeName());
		
		return item;		
	}
	
	public NopaperUsuarioUpdateDTO  parserUsuarioUpdate(NopaperUsuarioDTO nopaperUsuarioDTO) {
		
		NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO = new NopaperUsuarioUpdateDTO();
		
		if (nopaperUsuarioDTO.getId() != null) {
			nopaperUsuarioUpdateDTO.setId(nopaperUsuarioDTO.getId());
			nopaperUsuarioUpdateDTO.setName(nopaperUsuarioDTO.getName());
			nopaperUsuarioUpdateDTO.setRegistration(nopaperUsuarioDTO.getRegistration());
			nopaperUsuarioUpdateDTO.setEmail(nopaperUsuarioDTO.getEmail());
			nopaperUsuarioUpdateDTO.setInstitutionalEmail(nopaperUsuarioDTO.getInstitutionalEmail());
			nopaperUsuarioUpdateDTO.setExternalId(nopaperUsuarioDTO.getExternalId());
			nopaperUsuarioUpdateDTO.setDocument(nopaperUsuarioDTO.getDocument());
			nopaperUsuarioUpdateDTO.setIdCard(nopaperUsuarioDTO.getIdCard());
			nopaperUsuarioUpdateDTO.setStatus(nopaperUsuarioDTO.getStatus());
			nopaperUsuarioUpdateDTO.setUserName(nopaperUsuarioDTO.getUserName());
			nopaperUsuarioUpdateDTO.setUserStatusId(nopaperUsuarioDTO.getUserStatusId());
			nopaperUsuarioUpdateDTO.setUserAccountTypeId(nopaperUsuarioDTO.getUserAccountTypeId());
			nopaperUsuarioUpdateDTO.setUserAccountTypeName(nopaperUsuarioDTO.getUserAccountTypeName());
//			nopaperUsuarioUpdateDTO.setPrimaryUserGroupId(nopaperUsuarioDTO.getPrimaryUserGroupId());
			nopaperUsuarioUpdateDTO.setLegalType(nopaperUsuarioDTO.getLegalType());
			nopaperUsuarioUpdateDTO.setPhoneNumber(nopaperUsuarioDTO.getPhoneNumber());
			nopaperUsuarioUpdateDTO.setPrimaryUserGroup(nopaperUsuarioDTO.getPrimaryUserGroup());
			nopaperUsuarioUpdateDTO.setDate(nopaperUsuarioDTO.getDate());
			nopaperUsuarioUpdateDTO.setDateIdCard(nopaperUsuarioDTO.getDateIdCard());
			nopaperUsuarioUpdateDTO.setIdCardIssuer(nopaperUsuarioDTO.getIdCardIssuer());
			nopaperUsuarioUpdateDTO.setOrigin(nopaperUsuarioDTO.getOrigin());
			nopaperUsuarioUpdateDTO.setPasswordChangeRequired(false);
		}			
		return nopaperUsuarioUpdateDTO;
	}
	
	
	public NopaperUsuarioInsertDTO parserUsuarioInsert(NopaperUsuarioDTO nopaperUsuarioDTO) {
		
		NopaperUsuarioInsertDTO nopaperUsuarioInsertDTO = new NopaperUsuarioInsertDTO();
		
			nopaperUsuarioInsertDTO.setId(nopaperUsuarioDTO.getId());
			nopaperUsuarioInsertDTO.setName(nopaperUsuarioDTO.getName());
			nopaperUsuarioInsertDTO.setRegistration(nopaperUsuarioDTO.getRegistration());
			nopaperUsuarioInsertDTO.setPassword(nopaperUsuarioDTO.getPassword());
			nopaperUsuarioInsertDTO.setEmail(nopaperUsuarioDTO.getEmail());
			nopaperUsuarioInsertDTO.setInstitutionalEmail(nopaperUsuarioDTO.getInstitutionalEmail());
			nopaperUsuarioInsertDTO.setExternalId(nopaperUsuarioDTO.getExternalId());
			nopaperUsuarioInsertDTO.setDocument(nopaperUsuarioDTO.getDocument());
			nopaperUsuarioInsertDTO.setIdCard(nopaperUsuarioDTO.getIdCard());
			nopaperUsuarioInsertDTO.setStatus(nopaperUsuarioDTO.getStatus());
			nopaperUsuarioInsertDTO.setUserName(nopaperUsuarioDTO.getUserName());
			nopaperUsuarioInsertDTO.setUserStatusId(nopaperUsuarioDTO.getUserStatusId());
			nopaperUsuarioInsertDTO.setUserAccountTypeId(nopaperUsuarioDTO.getUserAccountTypeId());
			nopaperUsuarioInsertDTO.setUserAccountTypeName(nopaperUsuarioDTO.getUserAccountTypeName());
			nopaperUsuarioInsertDTO.setPrimaryUserGroupId(nopaperUsuarioDTO.getPrimaryUserGroupId());
			nopaperUsuarioInsertDTO.setLegalType(nopaperUsuarioDTO.getLegalType());
			nopaperUsuarioInsertDTO.setPhoneNumber(nopaperUsuarioDTO.getPhoneNumber());
			nopaperUsuarioInsertDTO.setPrimaryUserGroup(nopaperUsuarioDTO.getPrimaryUserGroup());
			nopaperUsuarioInsertDTO.setDate(nopaperUsuarioDTO.getDate());
			nopaperUsuarioInsertDTO.setDateIdCard(nopaperUsuarioDTO.getDateIdCard());
			nopaperUsuarioInsertDTO.setIdCardIssuer(nopaperUsuarioDTO.getIdCardIssuer());
			nopaperUsuarioInsertDTO.setOrigin(nopaperUsuarioDTO.getOrigin());			
		
		return nopaperUsuarioInsertDTO;		
	}
	
	public NopaperUserGroupDTO parserUsuarioGrupoUpdate(NopaperUsuarioUpdateDTO nopaperUsuarioUpdateDTO) {
		
		NopaperUserGroupDTO nopaperUserGroupDTO = new NopaperUserGroupDTO();
		
		nopaperUserGroupDTO.setUserAccountId(nopaperUsuarioUpdateDTO.getId());
		
		UserAccountGroups userAccountGroups = new UserAccountGroups();
		
		userAccountGroups.setAccountId(nopaperUsuarioUpdateDTO.getId());
		userAccountGroups.setGroupId(nopaperUsuarioUpdateDTO.getPrimaryUserGroup().getGroupId());
		userAccountGroups.setStatus(nopaperUsuarioUpdateDTO.getStatus());
		userAccountGroups.setPositionId(nopaperUsuarioUpdateDTO.getPrimaryUserGroup().getPositionId());
//		userAccountGroups.setResponsibleGroup(nopaperUsuarioUpdateDTO.getPrimaryUserGroup().isResponsibleGroup());
		userAccountGroups.setMainResponsibleGroup(nopaperUsuarioUpdateDTO.getPrimaryUserGroup().isMainResponsibleGroup());
		userAccountGroups.setIsPrimary(nopaperUsuarioUpdateDTO.getPrimaryUserGroup().getIsPrimary());
		
		UserAccountGroups[]  listaUserAccountGroups = new UserAccountGroups[1];	
		listaUserAccountGroups[0]= userAccountGroups;
		nopaperUserGroupDTO.setUserAccountGroups(listaUserAccountGroups);
		
		return nopaperUserGroupDTO;
	}
	

}
