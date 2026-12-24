self:
{ pkgs, lib, ... }:
{
  imports = [ ./hm/newtty.nix ];
  programs.newtty.package = lib.mkDefault self.packages.${pkgs.stdenv.hostPlatform.system}.default;
}
