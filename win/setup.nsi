Unicode true
!include "MUI2.nsh"
Name "Asystent QSO 1.2.1"
OutFile "Asystent-QSO-Setup-1.2.1.exe"
InstallDir "$LOCALAPPDATA\Programs\Asystent QSO"
RequestExecutionLevel user
SetCompressor zlib
!define MUI_ICON "win\icon.ico"
!define MUI_UNICON "win\icon.ico"
!define MUI_WELCOMEPAGE_TEXT "Asystent QSO 1.2.1 dla Windows x64 – wersja testowa. Zamknij poprzednią wersję przed instalacją. Dziennik pozostanie w profilu użytkownika."
!insertmacro MUI_PAGE_WELCOME
!insertmacro MUI_PAGE_COMPONENTS
!insertmacro MUI_PAGE_INSTFILES
!insertmacro MUI_PAGE_FINISH
!insertmacro MUI_UNPAGE_CONFIRM
!insertmacro MUI_UNPAGE_INSTFILES
!insertmacro MUI_LANGUAGE "Polish"
Section "Asystent QSO" APP
SectionIn RO
SetOutPath "$INSTDIR"
File /r "pack\*"
WriteUninstaller "$INSTDIR\Uninstall.exe"
CreateShortCut "$SMPROGRAMS\Asystent QSO.lnk" "$INSTDIR\Asystent-QSO.exe" "" "$INSTDIR\resources\app\icon.ico"
WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AsystentQSO" "DisplayName" "Asystent QSO"
WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AsystentQSO" "DisplayVersion" "1.2.1"
WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AsystentQSO" "Publisher" "SP3SDK"
WriteRegStr HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AsystentQSO" "UninstallString" '"$INSTDIR\Uninstall.exe"'
SectionEnd
Section "Skrót na pulpicie" DESK
CreateShortCut "$DESKTOP\Asystent QSO.lnk" "$INSTDIR\Asystent-QSO.exe" "" "$INSTDIR\resources\app\icon.ico"
SectionEnd
Section "Uninstall"
Delete "$SMPROGRAMS\Asystent QSO.lnk"
Delete "$DESKTOP\Asystent QSO.lnk"
DeleteRegKey HKCU "Software\Microsoft\Windows\CurrentVersion\Uninstall\AsystentQSO"
!include "remove.nsh"
Delete "$INSTDIR\Uninstall.exe"
RMDir "$INSTDIR"
SectionEnd
